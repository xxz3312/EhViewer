package com.hippo.ehviewer.ui.reader

/**
 * Maps original image indexes to book spreads. Landscape images can occupy a
 * full spread; after each landscape image the cover-alone rule is restarted.
 */
data class DoublePageLayout(
    private val spreads: List<IntRange>,
    private val pageIndexes: List<Int>,
) {
    val count: Int
        get() = spreads.size

    fun spreadForPage(page: Int): Int = pageIndexes[page]

    fun firstPage(spread: Int): Int = spreads[spread].first

    fun lastPage(spread: Int): Int = spreads[spread].last

    companion object {
        fun create(pageCount: Int, coverAlone: Boolean, widePages: Set<Int>): DoublePageLayout {
            val spreads = mutableListOf<IntRange>()
            val pageIndexes = MutableList(pageCount) { 0 }
            var page = 0
            var nextAlone = coverAlone
            while (page < pageCount) {
                val wide = page in widePages
                val alone = wide || nextAlone || page == pageCount - 1 || page + 1 in widePages
                // A wide image ends a pairing sequence; the next normal image
                // follows the same rule as the first image of the gallery.
                nextAlone = wide && coverAlone
                val last = if (alone) page else page + 1
                val spread = spreads.size
                spreads.add(page..last)
                for (index in page..last) {
                    pageIndexes[index] = spread
                }
                page = last + 1
            }
            return DoublePageLayout(spreads, pageIndexes)
        }
    }
}
