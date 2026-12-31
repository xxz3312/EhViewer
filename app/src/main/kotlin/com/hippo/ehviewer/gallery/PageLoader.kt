package com.hippo.ehviewer.gallery

import androidx.collection.SieveCache
import androidx.collection.mutableIntObjectMapOf
import arrow.fx.coroutines.ExitCase
import arrow.fx.coroutines.bracketCase
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.util.isAtLeastO
import com.ehviewer.core.util.withNonCancellableContext
import com.hippo.ehviewer.EhDB
import com.hippo.ehviewer.Settings
import com.hippo.ehviewer.image.Image
import com.hippo.ehviewer.image.ImageSource
import com.hippo.ehviewer.util.FileUtils
import com.hippo.ehviewer.util.OSUtils
import com.hippo.ehviewer.util.ReaderPriorityGate
import com.hippo.ehviewer.util.detectAds
import com.hippo.ehviewer.util.displayString
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.tarsin.coroutines.NamedMutex
import moe.tarsin.coroutines.withLock
import okio.Path

private val progressScope = CoroutineScope(Dispatchers.IO)
private const val MAX_CACHE_SIZE = 512 * 1024 * 1024
private const val MIN_CACHE_SIZE = 256 * 1024 * 1024

abstract class PageLoader(val scope: CoroutineScope, val info: GalleryInfo?, startPage: Int, val size: Int, val hasAds: Boolean = false) : AutoCloseable {
    var startPage = startPage.coerceIn(0, size - 1)

    private val jobs = mutableIntObjectMapOf<Job>()
    private val mutex = NamedMutex<Int>()
    private val decodeGate = ReaderPriorityGate(4)
    private val lock = ReentrantReadWriteLock()
    private var generation = 0
    private var closed = false

    private data class Viewport(
        val visible: List<Int>,
        val nearby: List<Int>,
        val width: Int,
        val doublePage: Boolean,
        val fullWidthPages: Set<Int>,
        val originalScale: Boolean,
    ) {
        fun targetWidth(index: Int): Int {
            if (width <= 0) return Image.defaultTargetWidth
            if (originalScale) return maxOf(Image.defaultTargetWidth, width * 3)
            val pageWidth = if (doublePage && index !in fullWidthPages) width / 2 else width
            return pageWidth.coerceAtLeast(1) * 3
        }

        fun priority(index: Int): Int = when (index) {
            in visible -> 0
            in nearby -> 1 + nearby.indexOf(index)
            else -> Int.MAX_VALUE
        }
    }

    @Volatile
    private var viewport = Viewport(listOf(this.startPage), emptyList(), 0, false, emptySet(), false)
    private var forward = true

    private val cache = SieveCache<Int, Image>(
        maxSize = if (isAtLeastO) {
            (OSUtils.totalMemory / 8).toInt().coerceIn(MIN_CACHE_SIZE, MAX_CACHE_SIZE)
        } else {
            (OSUtils.appMaxMemory / 3 * 2).toInt()
        },
        sizeOf = { _, v -> v.allocationSize.toInt() },
        onEntryRemoved = { k, o, n, _ -> if (o.unpin()) n ?: notifyPageWait(k) },
    )

    private suspend fun atomicallyDecodeAndUpdate(index: Int, width: Int, epoch: Int) {
        bracketCase(
            { openSource(index) },
            { src ->
                withNonCancellableContext {
                    val image = Image.decode(src, hasAds && detectAds(index, size), width)
                    lock.write {
                        if (!closed && epoch == generation && viewport.priority(index) != Int.MAX_VALUE) {
                            notifyPageSucceed(index, image)
                        } else {
                            image.unpin()
                        }
                    }
                }
            },
            { src, case -> if (case !is ExitCase.Completed) src.close() },
        )
    }

    val pages = (0 until size).map { Page(it) }

    private val prefetchPageCount = Settings.preloadImage.value

    fun restart() {
        synchronized(jobs) {
            lock.write {
                generation++
                cache.evictAll()
                pages.forEach(Page::reset)
            }
            jobs.forEach { _, job -> job.cancel() }
            jobs.clear()
        }
        viewport.visible.forEach(::request)
    }

    fun retryPage(index: Int, orgImg: Boolean = false) {
        notifyPageWait(index)
        lock.write { cache.remove(index) }
        onRequest(index, true, orgImg)
    }

    protected abstract fun prefetchPages(pages: List<Int>, bounds: IntRange)

    protected open fun onViewportChanged(visible: List<Int>, upcoming: List<Int>) = Unit

    protected abstract fun onRequest(index: Int, force: Boolean = false, orgImg: Boolean = false)

    fun notifyPageWait(index: Int, image: Image? = null) {
        pages[index].statusFlow.update { status ->
            if (image == null || (status is PageStatus.Ready && status.image === image) ||
                (status is PageStatus.Blocked && status.ad === image)
            ) {
                PageStatus.Queued
            } else {
                status
            }
        }
    }

    fun notifyPagePercent(index: Int, percent: Float) {
        pages[index].statusFlow.update {
            when (it) {
                is PageStatus.Loading -> it.apply { progress.update { percent } }
                is PageStatus.Ready, is PageStatus.Blocked -> it
                else -> PageStatus.Loading(MutableStateFlow(percent))
            }
        }
    }

    fun notifyPageSucceed(index: Int, image: Image, replaceCache: Boolean = true) {
        if (replaceCache) lock.write { cache[index] = image }
        pages[index].statusFlow.update { if (image.hasQrCode) PageStatus.Blocked(image) else PageStatus.Ready(image) }
    }

    fun notifyPageFailed(index: Int, error: String?) {
        pages[index].statusFlow.update { PageStatus.Error(error) }
    }

    override fun close() {
        synchronized(jobs) {
            lock.write {
                closed = true
                generation++
                cache.evictAll()
            }
            jobs.forEach { _, job -> job.cancel() }
            jobs.clear()
        }
        info?.run {
            progressScope.launch {
                EhDB.putReadProgress(gid, startPage)
            }
        }
    }

    abstract val title: String

    protected abstract fun getImageExtension(index: Int): String?

    fun getImageFilename(index: Int): String? = getImageExtension(index)?.let {
        FileUtils.sanitizeFilename("$title - ${index + 1}.${it.lowercase()}")
    }

    /** Called by the real viewport, not by off-screen pager compositions. */
    fun updateViewport(visible: List<Int>, width: Int, doublePage: Boolean, fullWidthPages: Set<Int>, originalScale: Boolean) {
        val foreground = visible.filter { it in pages.indices }.distinct().sorted()
        if (foreground.isEmpty() || width <= 0) return
        val previous = viewport.visible
        if (foreground.first() != previous.first()) {
            forward = foreground.first() > previous.first()
        }
        val upcoming = if (forward) {
            (foreground.last() + 1..(foreground.last() + prefetchPageCount).coerceAtMost(size - 1)).toList()
        } else {
            (foreground.first() - 1 downTo (foreground.first() - prefetchPageCount).coerceAtLeast(0)).toList()
        }
        // Decode only a small part of the existing disk read-ahead window.
        // In book mode prepare the next spread; no extra network pages are added.
        val nearby = upcoming.take(2)
        val next = Viewport(foreground, nearby, width, doublePage, fullWidthPages, originalScale)
        if (next == viewport) return
        viewport = next
        decodeGate.prioritiesChanged()
        onViewportChanged(foreground, upcoming)
        synchronized(jobs) {
            jobs.forEach { index, job ->
                if (next.priority(index) == Int.MAX_VALUE) job.cancel()
            }
        }
        foreground.forEach { index ->
            if (pages[index].status !is PageStatus.Error) request(index)
        }
        val pending = upcoming.filter { index ->
            when (pages[index].status) {
                PageStatus.Queued, is PageStatus.Loading -> true
                else -> false
            }
        }
        val first = minOf(foreground.first(), upcoming.minOrNull() ?: foreground.first())
        val last = maxOf(foreground.last(), upcoming.maxOrNull() ?: foreground.last())
        prefetchPages(pending, (first - 5).coerceAtLeast(0)..(last + 5).coerceAtMost(size - 1))
    }

    fun requestIfVisible(index: Int) {
        if (index in viewport.visible) request(index)
    }

    fun request(index: Int) {
        val width = viewport.targetWidth(index)
        val available = lock.write {
            if (closed) return
            val image = cache[index]
            if (image != null && image.decodeTargetWidth >= width) {
                if (pages[index].status == PageStatus.Queued) notifyPageSucceed(index, image, false)
                true
            } else {
                false
            }
        }
        if (!available) onRequest(index)
    }

    fun cancelRequest(index: Int) {
        synchronized(jobs) {
            if (viewport.priority(index) == Int.MAX_VALUE) jobs[index]?.cancel()
        }
    }

    abstract fun save(index: Int, file: Path): Boolean

    fun notifySourceReady(index: Int) = synchronized(jobs) {
        if (viewport.priority(index) == Int.MAX_VALUE) {
            if (pages[index].status is PageStatus.Loading) notifyPageWait(index)
            return@synchronized
        }
        if (jobs[index]?.isActive == true) return@synchronized
        val epoch = lock.read { if (closed) null else generation } ?: return@synchronized
        jobs[index] = scope.launch(Dispatchers.IO) {
            try {
                mutex.withLock(index) {
                    decodeGate.withPermit({ viewport.priority(index) }) {
                        while (viewport.priority(index) != Int.MAX_VALUE) {
                            val width = viewport.targetWidth(index)
                            val needsDecode = lock.write {
                                !closed && epoch == generation && (cache[index]?.decodeTargetWidth ?: 0) < width
                            }
                            if (!needsDecode) break
                            atomicallyDecodeAndUpdate(index, width, epoch)
                            // A spread can become full width while its first bitmap is decoding.
                            if (viewport.targetWidth(index) <= width) break
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                lock.write {
                    if (!closed && epoch == generation && viewport.priority(index) != Int.MAX_VALUE &&
                        cache[index] == null
                    ) {
                        notifyPageFailed(index, e.displayString())
                    }
                }
            }
        }
    }

    abstract fun openSource(index: Int): ImageSource
}
