package com.aritxonly.bdfun

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.feature.feed.application.FeedDetailUiState
import com.aritxonly.bdfun.ui.CommentScreen
import com.aritxonly.bdfun.ui.CommentScreenInsets
import com.aritxonly.bdfun.ui.CommentScreenLayout
import com.aritxonly.bdfun.ui.CommentScreenRequest
import com.aritxonly.bdfun.ui.LocalCommentThreadOverlayHost
import com.aritxonly.bdfun.ui.OneTakeBackHandler
import com.aritxonly.bdfun.ui.rememberStatusBarTop
import com.aritxonly.teakui.chrome.LocalTeakPageScrollState
import com.aritxonly.teakui.chrome.TeakChromeDefaults
import com.aritxonly.teakui.chrome.TeakScrollContainer
import com.aritxonly.teakui.theme.LocalTeakContentColors

@Composable
internal fun FeedDetailScreen(
    snapshot: FeedDetailUiState, actions: FeedDetailActions, onBack: () -> Unit,
    panes: FeedDetailPanes, commentRoot: Long = 0L, commentTarget: Long = 0L, commentScrollRequest: Int = 0,
) {
    OneTakeBackHandler(onBack = onBack)
    val article = rememberLazyListState()
    val top = TeakChromeDefaults.TopOverlayHeight
    // 让同一份评论运行时跨过分栏断点，避免重新发起首屏请求或丢失楼中楼。
    TeakScrollContainer(
        LocalTeakPageScrollState.current.scrollableState, Modifier.fillMaxSize(),
        maxWidth = if (panes.split) Dp.Infinity else null,
    ) {
        val splitInsets = if (panes.split) Modifier.statusBarsPadding()
            .padding(start = panes.start, end = panes.end, top = top) else Modifier
        Row(Modifier.fillMaxSize().then(splitInsets)) {
            if (panes.split) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        state = article,
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize().navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) { dynamicDetailBody(snapshot, actions) }
                }
                Box(Modifier.fillMaxHeight().width(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
            Box(panes.commentWidth?.let { Modifier.width(it).fillMaxHeight() } ?: Modifier.fillMaxSize()) {
                FeedDetailComments(snapshot, actions, onBack, panes, commentRoot, commentTarget, commentScrollRequest)
                // 只遮住楼中楼下方的评论列表，保留左栏正文及其图片的采样。
                val progress = LocalCommentThreadOverlayHost.current?.backdropProgress ?: 0f
                if (progress > 0f) {
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        translationY = (1f - progress.coerceIn(0f, 1f)) * size.height
                    }.background(LocalTeakContentColors.current.background))
                }
            }
        }
    }
}

@Composable
private fun FeedDetailComments(
    snapshot: FeedDetailUiState, actions: FeedDetailActions, onBack: () -> Unit,
    panes: FeedDetailPanes, commentRoot: Long, commentTarget: Long, commentScrollRequest: Int,
) {
    val detail = snapshot.detail
    val statusTop = rememberStatusBarTop()
    CommentScreen(
        request = CommentScreenRequest(
            aid = detail.id.toLongOrNull() ?: 0L, upMid = detail.mid, title = detail.name,
            commentOid = detail.commentOid.ifBlank { detail.id }, commentType = detail.commentType,
            focusRootRpid = commentRoot, focusTargetRpid = commentTarget,
        ),
        onBack = onBack,
        showCommentCount = panes.split,
        commentSectionIndex = panes.commentSectionIndex,
        scrollToSectionRequest = commentScrollRequest,
        layout = CommentScreenLayout(
            bare = true, flatList = true, compactHeaderSpacing = true,
            trackBackProgress = true, scrollTop = true,
            immersiveStatusBar = !panes.split,
            threadPaneWidth = panes.commentWidth,
            threadPlayerBottom = if (panes.split) statusTop + TeakChromeDefaults.TopOverlayHeight else null,
            insets = CommentScreenInsets(
                top = 4.dp,
                refreshIndicatorTop = if (panes.split) 4.dp else
                    statusTop + TeakChromeDefaults.TopBarHeight + TeakChromeDefaults.LargeTitleTopSpacer,
            ),
        ),
        header = if (panes.split) null else ({ dynamicDetailHeader(snapshot, actions) }),
    )
}
