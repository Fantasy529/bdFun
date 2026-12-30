package com.aritxonly.bdfun.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.design.AdaptiveCardShape
import com.aritxonly.bdfun.design.rememberCardShape

internal val FeedCardShape: AdaptiveCardShape
    @Composable get() = rememberCardShape(16.dp)

internal val LargeCardShape: AdaptiveCardShape
    @Composable get() = rememberCardShape(14.dp)

internal val TitleBlockHeight = 36.dp
