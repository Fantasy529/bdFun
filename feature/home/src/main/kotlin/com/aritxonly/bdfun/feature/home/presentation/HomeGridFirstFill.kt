package com.aritxonly.bdfun.feature.home.presentation

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first

/** 只分摊宽屏小卡第一次填满视口的工作，恢复滚动位置、刷新和追加仍使用完整列表。 */
internal class HomeGridFirstFill(private val columns: Int) {
    var limit by mutableIntStateOf(if (columns >= 4) columns else Int.MAX_VALUE)
        private set

    fun count(total: Int, hasBoundary: Boolean): Int =
        if (hasBoundary || total < 12) total else minOf(total, limit)

    fun advance(total: Int, scrollable: Boolean) {
        limit = when {
            scrollable || total < 12 || limit >= total - columns -> Int.MAX_VALUE
            else -> limit + columns
        }
    }
}

@Composable
internal fun rememberHomeGridFirstFill(
    state: HomeFeedState, columns: GridCells, width: Dp, largeCards: Boolean,
): HomeGridFirstFill {
    val grid = state.gridState
    val density = LocalDensity.current
    val fill = remember(grid, columns, width, density, largeCards) {
        val fresh = !largeCards && width >= 600.dp && grid.layoutInfo.totalItemsCount == 0 &&
            grid.firstVisibleItemIndex == 0 && grid.firstVisibleItemScrollOffset == 0
        val count = if (!fresh) 0 else with(columns) {
            with(density) { calculateCrossAxisCellSizes((width - 24.dp).roundToPx(), 10.dp.roundToPx()).size }
        }
        HomeGridFirstFill(count)
    }
    LaunchedEffect(fill) {
        // 等上一行完成布局再放下一行。视口一满，让 LazyGrid 自己预取其余项目。
        while (fill.limit != Int.MAX_VALUE) {
            snapshotFlow { grid.layoutInfo.totalItemsCount }.first { it > 0 && it >= minOf(fill.limit, state.videos.size) }
            withFrameNanos { }
            fill.advance(state.videos.size, grid.canScrollForward || grid.isScrollInProgress || state.refreshBoundary != null)
        }
    }
    return fill
}
