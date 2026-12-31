package eu.kanade.tachiyomi.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ehviewer.core.ui.component.Slider
import com.ehviewer.core.ui.component.defaultMaxTickCount
import com.ehviewer.core.ui.util.HapticFeedbackType
import com.ehviewer.core.ui.util.LocalWindowSizeClass
import com.ehviewer.core.ui.util.isExpanded
import com.ehviewer.core.ui.util.rememberHapticFeedback
import com.hippo.ehviewer.gallery.PageLoader
import com.hippo.ehviewer.gallery.ReaderThumbnailLoader

@Composable
fun ChapterNavigator(
    isRtl: Boolean,
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
    containerColor: Color,
    thumbnailLoader: ReaderThumbnailLoader?,
    pageLoader: PageLoader,
    deferSeek: Boolean = false,
) = CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
    val windowSizeClass = LocalWindowSizeClass.current
    val horizontalPadding = if (windowSizeClass.isExpanded) 24.dp else 16.dp
    var pendingPage by remember(thumbnailLoader, deferSeek) { mutableStateOf<Int?>(null) }
    val previewPage = pendingPage ?: currentPage
    Column {
        if (thumbnailLoader != null) {
            ReaderThumbnailStrip(
                pageLoader = pageLoader,
                thumbnailLoader = thumbnailLoader,
                selectedPage = previewPage,
                onPageSelected = { page ->
                    pendingPage = null
                    onSliderValueChange(page)
                },
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding).clip(MaterialTheme.shapes.extraLarge).background(containerColor).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "$previewPage", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            val steps = totalPages - 2
            val maxTickCount = defaultMaxTickCount()
            val interactionSource = remember { MutableInteractionSource() }
            if (steps < maxTickCount) {
                val sliderDragged by interactionSource.collectIsDraggedAsState()
                val hapticFeedback = rememberHapticFeedback()
                LaunchedEffect(previewPage) {
                    if (sliderDragged) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.MOVE)
                    }
                }
            }
            Slider(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                value = previewPage,
                valueRange = 1..totalPages,
                steps = steps,
                onValueChange = { page ->
                    if (thumbnailLoader == null && !deferSeek) onSliderValueChange(page) else pendingPage = page
                },
                onValueChangeFinished = {
                    pendingPage?.let(onSliderValueChange)
                    pendingPage = null
                },
                maxTickCount = maxTickCount,
                interactionSource = interactionSource,
            )
            Text(text = "$totalPages", style = MaterialTheme.typography.labelLarge)
        }
    }
}
