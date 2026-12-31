package com.hippo.ehviewer.gallery

import android.util.LruCache
import com.ehviewer.core.model.GalleryPreview

/**
 * Shares preview metadata between the gallery detail and reader. Bitmaps remain in
 * Coil's existing memory/disk cache (including V2 sprite sheets).
 */
object GalleryPreviewCache {
    private class Entry {
        var pageSize = 0
        val previews = LruCache<Int, GalleryPreview>(2048)
    }

    private val galleries = LruCache<String, Entry>(12)

    @Synchronized
    fun store(key: String, previews: List<GalleryPreview>, firstPage: Boolean = false) {
        if (previews.isEmpty()) return
        val entry = galleries.get(key) ?: Entry().also { galleries.put(key, it) }
        if (firstPage) entry.pageSize = previews.size
        previews.forEach { entry.previews.put(it.position, it) }
    }

    @Synchronized
    fun get(key: String, position: Int): GalleryPreview? = galleries.get(key)?.previews?.get(position)

    @Synchronized
    fun pageSize(key: String): Int = galleries.get(key)?.pageSize ?: 0
}
