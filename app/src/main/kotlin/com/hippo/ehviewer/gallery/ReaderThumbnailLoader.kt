package com.hippo.ehviewer.gallery

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.ehviewer.core.files.openFileDescriptor
import com.ehviewer.core.model.GalleryPreview
import com.hippo.ehviewer.client.EhEngine
import com.hippo.ehviewer.client.EhUrl
import com.hippo.ehviewer.image.ByteBufferSource
import com.hippo.ehviewer.image.ImageSource
import com.hippo.ehviewer.image.PathSource
import java.io.InputStream
import java.nio.ByteBuffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import moe.tarsin.coroutines.NamedMutex
import moe.tarsin.coroutines.withLock

sealed interface ReaderThumbnail {
    data class Local(val bitmap: Bitmap) : ReaderThumbnail
    data class Remote(val preview: GalleryPreview) : ReaderThumbnail
}

/** Never requests a full-size online reader page just to produce a thumbnail. */
class ReaderThumbnailLoader(private val loader: PageLoader, initialPreviews: List<GalleryPreview>) {
    private val info = loader.info
    private val key = info?.takeIf { it.gid > 0 && it.token.isNotBlank() }?.let {
        EhUrl.getGalleryDetailUrl(it.gid, it.token)
    }
    private val remoteLock = Mutex()
    private val localLimit = Semaphore(2)
    private val localLock = NamedMutex<Int>()
    private val local = object : LruCache<Int, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: Int, value: Bitmap) = value.allocationByteCount
    }

    init {
        key?.let { GalleryPreviewCache.store(it, initialPreviews, firstPage = true) }
    }

    suspend fun load(index: Int): ReaderThumbnail? {
        if (index !in 0 until loader.size || loader.pages[index].status is PageStatus.Blocked) return null
        // Local sources are preferred so downloaded/archived galleries work offline.
        local.get(index)?.let { return ReaderThumbnail.Local(it) }
        // Tie archive extraction to the loader's structured lifetime so its native
        // resources are not closed while a thumbnail is still being decoded.
        val bitmap = localLock.withLock(index) {
            // Recheck after waiting for an overlapping request for the same page.
            local.get(index)?.let { return@withLock it }
            val job = loader.scope.async(Dispatchers.IO) {
                localLimit.withPermit {
                    attempt { loader.openSource(index).use { it.thumbnail() } }
                }
            }
            val decoded = try {
                job.await()
            } finally {
                job.cancel()
            }
            decoded?.also { local.put(index, it) }
        }
        if (bitmap != null) return ReaderThumbnail.Local(bitmap)
        val galleryKey = key ?: return null
        val gallery = info ?: return null
        return remoteLock.withLock {
            GalleryPreviewCache.get(galleryKey, index)?.let { return@withLock ReaderThumbnail.Remote(it) }
            var pageSize = GalleryPreviewCache.pageSize(galleryKey)
            if (pageSize == 0) {
                val first = attempt { EhEngine.getPreviewList(galleryKey).previews }.orEmpty()
                GalleryPreviewCache.store(galleryKey, first, firstPage = true)
                pageSize = first.size
                if (pageSize == 0) return@withLock null
            }
            GalleryPreviewCache.get(galleryKey, index)?.let { return@withLock ReaderThumbnail.Remote(it) }
            val url = EhUrl.getGalleryDetailUrl(gallery.gid, gallery.token, index / pageSize)
            val previews = attempt { EhEngine.getPreviewList(url).previews }.orEmpty()
            GalleryPreviewCache.store(galleryKey, previews)
            GalleryPreviewCache.get(galleryKey, index)?.let { ReaderThumbnail.Remote(it) }
        }
    }

    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

private fun ImageSource.thumbnail(): Bitmap? {
    fun decode(options: BitmapFactory.Options): Bitmap? = when (this) {
        is PathSource -> source.openFileDescriptor("r").use {
            BitmapFactory.decodeFileDescriptor(it.fileDescriptor, null, options)
        }
        is ByteBufferSource -> BitmapFactory.decodeStream(BufferInputStream(source.duplicate()), null, options)
    }

    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    decode(options)
    if (options.outWidth <= 0 || options.outHeight <= 0) return null
    var sample = 1
    val largest = maxOf(options.outWidth, options.outHeight)
    while (largest / sample > 384) sample *= 2
    options.inSampleSize = sample
    options.inJustDecodeBounds = false
    return decode(options)
}

private class BufferInputStream(private val buffer: ByteBuffer) : InputStream() {
    override fun read(): Int = if (buffer.hasRemaining()) buffer.get().toInt() and 0xff else -1

    override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (!buffer.hasRemaining()) return -1
        val count = minOf(length, buffer.remaining())
        buffer.get(bytes, offset, count)
        return count
    }

    override fun available(): Int = buffer.remaining()

    override fun skip(n: Long): Long {
        val count = n.coerceIn(0, buffer.remaining().toLong()).toInt()
        buffer.position(buffer.position() + count)
        return count.toLong()
    }
}
