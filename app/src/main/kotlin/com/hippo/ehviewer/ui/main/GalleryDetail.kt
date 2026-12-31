package com.hippo.ehviewer.ui.main

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.NoAccounts
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.model.GalleryDetail
import com.ehviewer.core.model.GalleryInfo
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.big.SadAndroid
import com.ehviewer.core.ui.util.LocalWindowSizeClass
import com.ehviewer.core.ui.util.TransitionsVisibilityScope
import com.ehviewer.core.ui.util.detailThumbGenerator
import com.ehviewer.core.ui.util.isExpanded
import com.hippo.ehviewer.client.EhUtils

@Composable
fun GalleryDetailHeaderInfoCard(
    detail: GalleryDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = detail.run {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.medium,
    ) {
        ProvideTextStyle(MaterialTheme.typography.labelMedium) {
            Row(modifier = Modifier.padding(8.dp)) {
                Text(text = language.orEmpty())
                Spacer(modifier = Modifier.width(16.dp).weight(1f))
                Text(text = size.orEmpty())
            }
            Row(modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = stringResource(id = R.string.favored_times, favoriteCount),
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(modifier = Modifier.width(16.dp).weight(1f))
                Text(
                    text = posted.orEmpty(),
                    modifier = Modifier.alignByBaseline(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
context(_: SharedTransitionScope, _: TransitionsVisibilityScope)
fun GalleryDetailHeaderCard(
    info: GalleryInfo,
    onInfoCardClick: () -> Unit,
    onUploaderChipClick: () -> Unit,
    onBlockUploaderIconClick: () -> Unit,
    onCategoryChipClick: () -> Unit,
    modifier: Modifier = Modifier,
    tabletAside: (@Composable () -> Unit)? = null,
) {
    val expandedLayout = LocalWindowSizeClass.current.isExpanded
    val coverWidth = dimensionResource(com.hippo.ehviewer.R.dimen.gallery_detail_thumb_width)
    val coverHeight = dimensionResource(com.hippo.ehviewer.R.dimen.gallery_detail_thumb_height)
    ElevatedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        @Composable
        fun Cover(coverModifier: Modifier) {
            with(detailThumbGenerator) {
                EhThumbCard(key = remember(info.gid) { info }, modifier = coverModifier)
            }
        }

        @Composable
        fun Metadata(metadataModifier: Modifier, showTitle: Boolean = true) {
            Column(metadataModifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showTitle) {
                    Text(
                        text = EhUtils.getSuitableTitle(info),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (tabletAside == null) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(text = info.rating.toString(), style = MaterialTheme.typography.labelLarge)
                    }
                    if (info.pages > 0) {
                        Text(
                            text = pluralStringResource(R.plurals.page_count, info.pages, info.pages),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = onCategoryChipClick,
                        label = { Text(EhUtils.getCategory(info.category).uppercase(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Default.Label, contentDescription = null) },
                    )
                    AssistChip(
                        onClick = onUploaderChipClick,
                        label = { Text(info.uploader.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.NoAccounts,
                                contentDescription = stringResource(R.string.filter_uploader),
                                modifier = Modifier.clickable(onClick = onBlockUploaderIconClick),
                            )
                        },
                    )
                }
                (info as? GalleryDetail)?.let {
                    GalleryDetailHeaderInfoCard(
                        detail = it,
                        onClick = onInfoCardClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (expandedLayout) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp)) {
                val tabletCoverWidth = minOf(coverWidth + 32.dp, maxWidth * 0.37f)
                val tabletCoverHeight = tabletCoverWidth * (coverHeight.value / coverWidth.value)
                val canPlaceCoverBesideMetadata = maxWidth >= tabletCoverWidth + 172.dp
                if (tabletAside != null && maxWidth >= 720.dp) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Cover(Modifier.size(tabletCoverWidth, tabletCoverHeight))
                        Metadata(Modifier.weight(1.45f))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Column(Modifier.widthIn(max = 320.dp).fillMaxWidth()) {
                                tabletAside()
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (canPlaceCoverBesideMetadata) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Cover(Modifier.size(tabletCoverWidth, tabletCoverHeight))
                                Metadata(Modifier.weight(1f))
                            }
                        } else {
                            Cover(Modifier.size(coverWidth, coverHeight))
                            Metadata(Modifier.fillMaxWidth())
                        }
                        tabletAside?.invoke()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = EhUtils.getSuitableTitle(info),
                    style = MaterialTheme.typography.headlineSmall,
                )
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth >= coverWidth + 156.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Cover(Modifier.size(coverWidth, coverHeight))
                            Metadata(Modifier.weight(1f), showTitle = false)
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Cover(Modifier.size(coverWidth, coverHeight))
                            Metadata(Modifier.fillMaxWidth(), showTitle = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryDetailErrorTip(error: String, onClick: () -> Unit) = Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
) {
    Icon(
        imageVector = EhIcons.Big.Default.SadAndroid,
        contentDescription = null,
        modifier = Modifier.clickable(onClick = onClick),
    )
    Spacer(modifier = Modifier.size(8.dp))
    Text(
        text = error,
        modifier = Modifier.widthIn(max = 228.dp),
    )
}
