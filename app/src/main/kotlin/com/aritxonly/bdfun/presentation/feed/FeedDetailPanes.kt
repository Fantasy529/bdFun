package com.aritxonly.bdfun

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal data class FeedDetailPanes(
    val commentWidth: Dp? = null,
    val start: Dp = 0.dp,
    val end: Dp = 0.dp,
) {
    val split get() = commentWidth != null
    // 单栏列表开头是大标题和动态正文，双栏的评论排序行直接从 0 开始。
    val commentSectionIndex get() = if (split) 0 else 2
}

internal fun BoxScope.commentOverlay(panes: FeedDetailPanes): Modifier = if (panes.commentWidth != null) {
    Modifier.align(Alignment.BottomEnd).padding(end = panes.end).width(panes.commentWidth)
} else {
    Modifier.align(Alignment.BottomCenter).widthIn(max = 600.dp)
}

internal fun feedDetailPanes(width: Dp, start: Dp, end: Dp): FeedDetailPanes {
    val available = width - start - end
    if (available < 736.dp) return FeedDetailPanes()
    // 给四个固定操作和输入入口留足空间，超宽窗口仍保持适合阅读的行长。
    val comments = (available * 0.42f).coerceIn(368.dp, 520.dp)
    return FeedDetailPanes(comments, start, end)
}

@Composable
internal fun currentFeedDetailPanes(): FeedDetailPanes {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing.asPaddingValues()
    val width = LocalWindowInfo.current.containerSize.width
    return feedDetailPanes(
        with(density) { width.toDp() },
        safe.calculateStartPadding(direction),
        safe.calculateEndPadding(direction),
    )
}
