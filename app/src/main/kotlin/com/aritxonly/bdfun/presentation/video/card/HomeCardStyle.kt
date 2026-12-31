package com.aritxonly.bdfun.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.design.AdaptiveCardShape
import com.aritxonly.bdfun.design.CardLevel
import com.aritxonly.bdfun.design.rememberRoundedContentCardShape
import com.aritxonly.bdfun.design.rememberTwoColumnHomeCardShape
import com.aritxonly.bdfun.feature.home.presentation.HomeCardLayout

/** 网格项本身是独立外卡。裁剪和转场都走显式根级，避免高密度列表重复订阅父层。 */
internal val FeedCardShape: AdaptiveCardShape
    @Composable get() = rememberRoundedContentCardShape(CardLevel.Outer)

@Composable
internal fun homeFeedCardShape(layout: HomeCardLayout): AdaptiveCardShape = when (layout) {
    HomeCardLayout.TwoColumn -> rememberTwoColumnHomeCardShape()
    HomeCardLayout.Large, HomeCardLayout.Adaptive -> FeedCardShape
}

internal val TitleBlockHeight = 36.dp
