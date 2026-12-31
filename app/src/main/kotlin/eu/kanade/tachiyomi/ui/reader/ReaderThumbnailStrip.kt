package eu.kanade.tachiyomi.ui.reader

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hippo.ehviewer.gallery.PageLoader
import com.hippo.ehviewer.gallery.PageStatus
import com.hippo.ehviewer.gallery.ReaderThumbnail
import com.hippo.ehviewer.gallery.ReaderThumbnailLoader
import com.hippo.ehviewer.ui.main.EhPreviewCard
import kotlinx.coroutines.delay

@Composable
fun ReaderThumbnailStrip(
    pageLoader: PageLoader,
    thumbnailLoader: ReaderThumbnailLoader,
    selectedPage: Int,
    onPageSelected: (Int) -> Unit,
) {
    val compact = LocalConfiguration.current.screenHeightDp < 420
    val width = if (compact) 58.dp else 80.dp
    val height = if (compact) 74.dp else 108.dp
    val selectedIndex = (selectedPage - 1).coerceIn(0, pageLoader.size - 1)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    LaunchedEffect(selectedIndex) {
        // The symmetric content padding places the requested item in the center.
        state.scrollToItem(selectedIndex)
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val sidePadding = ((maxWidth - width) / 2).coerceAtLeast(0.dp)
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = sidePadding, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(pageLoader.size, key = { it }) { index ->
                ReaderThumbnailItem(
                    pageLoader = pageLoader,
                    loader = thumbnailLoader,
                    index = index,
                    selected = index == selectedIndex,
                    width = width,
                    height = height,
                    onClick = { onPageSelected(index + 1) },
                )
            }
        }
    }
}

@Composable
private fun ReaderThumbnailItem(
    pageLoader: PageLoader,
    loader: ReaderThumbnailLoader,
    index: Int,
    selected: Boolean,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    val status by pageLoader.pages[index].statusFlow.collectAsState()
    val blocked = status is PageStatus.Blocked
    val ready = status is PageStatus.Ready
    val thumbnail by produceState<ReaderThumbnail?>(null, loader, index, blocked, ready) {
        value = null
        if (!blocked) {
            // During rapid scrubbing, only items that remain visible are loaded.
            delay(120)
            value = loader.load(index)
        }
    }
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(width, height)
                .semantics { this.selected = selected }
                .clip(shape)
                .background(colors.surfaceContainerHighest)
                .border(if (selected) 3.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
                .padding(3.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (val result = thumbnail.takeUnless { blocked }) {
                is ReaderThumbnail.Remote -> EhPreviewCard(
                    model = result.preview,
                    onClick = onClick,
                    modifier = Modifier.fillMaxSize(),
                )
                is ReaderThumbnail.Local -> Image(
                    bitmap = result.bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick),
                    contentScale = ContentScale.Fit,
                )
                null -> Box(Modifier.fillMaxSize().clickable(onClick = onClick), contentAlignment = Alignment.Center) {
                    Text("—", color = colors.onSurfaceVariant)
                }
            }
        }
        Text(
            text = "${index + 1}",
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) colors.primary else colors.surfaceContainer)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 2.dp),
        )
    }
}
