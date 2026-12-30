package com.aritxonly.bdfun.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.design.CardLevel
import com.aritxonly.bdfun.design.rememberCardShape
import com.aritxonly.bdfun.design.AdaptiveCardShape

@Composable
internal fun rememberCardRadiusPx(anchor: OneTakeAnchor, shape: AdaptiveCardShape): () -> Float {
    val density = LocalDensity.current
    return remember(anchor, shape, density) { { shape.radiusPx(anchor.coordinates, density) } }
}

/** 整行负责点击和转场位置，圆角只取实际封面的尺寸。 */
internal class CoverClip(shape: AdaptiveCardShape, density: Density) {
    private var coordinates: LayoutCoordinates? = null
    val modifier = Modifier.onPlaced { coordinates = it }.clip(shape)
    val radiusPx = { shape.radiusPx(coordinates, density) }
}

@Composable
internal fun rememberCoverClip(defaultRadius: Dp = 10.dp): CoverClip {
    val shape = rememberCardShape(defaultRadius, CardLevel.Inner)
    val density = LocalDensity.current
    return remember(shape, density) { CoverClip(shape, density) }
}
