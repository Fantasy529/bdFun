package com.aritxonly.bdfun.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** 首页推荐双排小卡的标题/作者层级；我的页、热门页等复用同一组字号。 */
internal const val VideoCardTitleFontSizeSp = 13.5f
internal const val VideoCardTitleLineHeightSp = 18f
internal const val VideoCardOwnerFontSizeSp = 11f
internal const val VideoCardOwnerLineHeightSp = 14f

/** 热门区小卡片与普通网格卡的差异；不传时完全保持原样。 */
internal data class GridCardStyle(
    val titleLineHeightSp: Float = VideoCardTitleLineHeightSp,
    val textScale: Float = 1f,
    val metricsScale: Float = 1f,
    val showDanmaku: Boolean = true,
)

internal val LocalGridCardStyle = staticCompositionLocalOf { GridCardStyle() }
