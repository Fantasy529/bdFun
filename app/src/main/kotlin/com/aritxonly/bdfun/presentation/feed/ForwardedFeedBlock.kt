package com.aritxonly.bdfun.ui

import com.aritxonly.bdfun.design.CardParent
import com.aritxonly.bdfun.design.clipCard
import com.aritxonly.bdfun.design.rememberCardParent
import com.aritxonly.bdfun.design.rememberCardShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.core.model.feed.FeedItem
import com.aritxonly.bdfun.core.model.video.VideoItem
import com.aritxonly.bdfun.feature.settings.presentation.LocalSettingsBindings
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ForwardedFeedBlock(
    item: FeedItem,
    parent: CardParent?,
    onOpen: () -> Unit,
    onOpenVideo: (VideoItem) -> Unit,
    autoPlay: Boolean,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onMore: ((FeedItem, com.aritxonly.teakui.navigation.TeakMorphMenuState) -> Unit)? = null,
) {
    val colors = MiuixTheme.colorScheme
    val context = LocalContext.current
    val forwardedOneTake = rememberOneTakeAnchor()
    val density = LocalDensity.current
    val shape = rememberCardShape(defaultRadius = 12.dp, parent = parent)
    val forwardedParent = rememberCardParent(shape)
    val photo = LocalPhotoViewer.current
    val settings = LocalSettingsBindings.current
    val source = rememberPhotoViewerSource()
    Column(
        modifier = Modifier
            .then(forwardedOneTake.modifier)
            .fillMaxWidth()
            .then(forwardedParent.modifier)
            .clipCard(shape)
            .background(colors.surfaceContainerHigh)
            .clickable(interactionSource = null, indication = null) {
                forwardedOneTake.openFeed(context, item, shape.radiusPx(forwardedOneTake.coordinates, density)) { onOpen() }
            }
            .padding(10.dp),
    ) {
        ForwardedFeedAuthor(item, onMore)
        ForwardedFeedText(item)
        if (item.images.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FeedImageGrid(
                images = item.images,
                parent = forwardedParent,
                imageAspectRatios = item.imageAspectRatios,
                onOpen = { url, rect, radius, origins ->
                    photo.open(
                        source = source,
                        images = item.images,
                        index = item.images.indexOf(url),
                        origin = rect,
                        originRadiusPx = radius,
                        origins = origins,
                        imageAspectRatios = item.imageAspectRatios,
                        footerExpandedOnOpen = settings.photoViewerDynamicInfo,
                        footer = { expanded, animationsEnabled, toggle ->
                            FeedViewerFooter(item, item.liked, expanded, toggle, {}, onOpen, onOpen, animationsEnabled)
                        },
                    )
                },
            )
        }
        item.liveRecommendation?.let { live ->
            Spacer(Modifier.height(10.dp))
            FeedLiveCard(live, parent = forwardedParent)
        }
        item.video?.let { video ->
            Spacer(Modifier.height(8.dp))
            FeedVideoCard(
                video = video,
                parent = forwardedParent,
                isCollection = item.isCollection,
                isCharge = item.isCharge,
                autoPlay = autoPlay,
                muted = muted,
                onOpenVideo = onOpenVideo,
                onToggleMute = onToggleMute,
            )
        }
    }
}
