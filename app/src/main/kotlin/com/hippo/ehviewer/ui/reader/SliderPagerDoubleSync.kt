package com.hippo.ehviewer.ui.reader

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.hippo.ehviewer.gallery.PageLoader
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull

@Stable
class SliderPagerDoubleSync(
    private val lazyListState: LazyListState,
    private val pagerState: PagerState,
    private val pageLoader: PageLoader,
    private val spreadLayout: DoublePageLayout?,
) {
    private val doublePage = spreadLayout != null
    private var sliderFollowPager by mutableStateOf(true)
    var sliderValue by mutableIntStateOf(pageLoader.startPage + 1)
        private set

    val displayedPage: Int
        get() = if (doublePage) originalIndex(pagerState.settledPage) + 1 else sliderValue

    val navigationPage: Int
        get() = if (doublePage && sliderFollowPager) displayedPage else sliderValue

    fun sliderScrollTo(index: Int) {
        sliderFollowPager = false
        sliderValue = index.coerceIn(1, pageLoader.size)
        if (doublePage) pageLoader.startPage = sliderValue - 1
    }

    fun reset() {
        sliderFollowPager = true
    }

    fun anchorForLayoutChange(): Int {
        val selectedPage = sliderValue - 1
        return if (!sliderFollowPager) selectedPage else originalIndex(pagerState.currentPage)
    }

    private fun pagerIndex(page: Int) = spreadLayout?.spreadForPage(page) ?: page

    private fun originalIndex(spread: Int) = spreadLayout?.firstPage(spread) ?: spread

    fun currentPageFlow(webtoon: Boolean) = if (webtoon) {
        snapshotFlow {
            with(lazyListState.layoutInfo) {
                visibleItemsInfo.lastOrNull {
                    it.offset <= maxOf(viewportStartOffset, viewportEndOffset - it.size)
                }?.index
            }
        }.filterNotNull()
    } else {
        snapshotFlow { originalIndex(if (doublePage) pagerState.settledPage else pagerState.currentPage) }
    }

    @Composable
    fun Sync(webtoon: Boolean, onPageSelected: () -> Unit) {
        val currentIndexFlow = remember(this, webtoon) {
            val initialIndex = sliderValue - 1
            sliderFollowPager = if (webtoon) {
                lazyListState.firstVisibleItemIndex == initialIndex
            } else {
                pagerState.currentPage == pagerIndex(initialIndex)
            }
            currentPageFlow(webtoon)
        }
        if (sliderFollowPager) {
            LaunchedEffect(currentIndexFlow) {
                if (doublePage && !webtoon) {
                    var initial = true
                    currentIndexFlow.collect { index ->
                        val changed = sliderValue != index + 1
                        // The first original image of the settled spread is the
                        // canonical page for progress, indicator and thumbnails.
                        sliderValue = index + 1
                        pageLoader.startPage = index
                        if (!initial && changed) onPageSelected()
                        initial = false
                    }
                } else {
                    currentIndexFlow.drop(1).collect { index ->
                        sliderValue = index + 1
                        pageLoader.startPage = index
                        onPageSelected()
                    }
                }
            }
        } else {
            LaunchedEffect(this, webtoon) {
                snapshotFlow { sliderValue - 1 }.collectLatest { index ->
                    if (webtoon) {
                        lazyListState.scrollToItem(index)
                    } else {
                        pagerState.animateScrollToPage(pagerIndex(index))
                    }
                    if (doublePage && !webtoon) {
                        // Dragging to either image of a spread lands on that
                        // spread; once settled, use its first image everywhere.
                        val settledIndex = originalIndex(pagerState.settledPage)
                        pageLoader.startPage = settledIndex
                        sliderFollowPager = true
                        sliderValue = settledIndex + 1
                    } else {
                        pageLoader.startPage = index
                    }
                }
            }
        }
    }
}

@Stable
@Composable
fun rememberSliderPagerDoubleSyncState(
    lazyListState: LazyListState,
    pagerState: PagerState,
    pageLoader: PageLoader,
    spreadLayout: DoublePageLayout?,
): SliderPagerDoubleSync = remember(lazyListState, pagerState, pageLoader, spreadLayout) {
    SliderPagerDoubleSync(lazyListState, pagerState, pageLoader, spreadLayout)
}
