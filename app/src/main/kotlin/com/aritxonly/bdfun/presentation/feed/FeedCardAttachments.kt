package com.aritxonly.bdfun.ui

import com.aritxonly.bdfun.design.CardParent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.core.model.feed.FeedItem
import com.aritxonly.bdfun.core.model.video.VideoItem

@Composable
internal fun FeedCardAttachments(
    item: FeedItem, actions: FeedCardActions, presentation: FeedCardPresentation,
    parent: CardParent?,
    onOpenVideo: (VideoItem) -> Unit,
) {

    item.liveRecommendation?.let { live ->
        Spacer(Modifier.height(10.dp))
        FeedLiveCard(live, parent = parent)
    }
    item.video?.let { video ->
        Spacer(Modifier.height(8.dp))
        FeedVideoCard(
            video = video,
            parent = parent,
            isCollection = item.isCollection,
            isCharge = item.isCharge,
            autoPlay = presentation.autoPlay,
            muted = presentation.muted,
            onOpenVideo = onOpenVideo,
            onToggleMute = actions.onToggleMute,
        )
    }

    item.orig?.let { orig ->
        Spacer(Modifier.height(8.dp))
        ForwardedFeedBlock(
            item = orig,
            parent = parent,
            onMore = actions.onOriginalMore,
            onOpen = { actions.onOpenForwarded(orig) },
            onOpenVideo = onOpenVideo,
            autoPlay = presentation.autoPlay,
            muted = presentation.muted,
            onToggleMute = actions.onToggleMute,
        )
    }

}
