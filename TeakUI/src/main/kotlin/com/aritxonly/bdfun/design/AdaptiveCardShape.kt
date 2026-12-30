package com.aritxonly.bdfun.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.aritxonly.teakui.teakContainerRadius
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.UnevenRoundedRectangle

// 只传递可见卡片的层级。列表滚动和父卡尺寸变化都不需要更新后代。
private val LocalParentCardLevel = compositionLocalOf<CardLevel?> { null }

/** 仅在有独立子卡的内容槽使用。直角外层和独立窗口可用 enabled=false 隔断继承。 */
@Composable
fun CardBoundary(shape: AdaptiveCardShape, enabled: Boolean = true, content: @Composable () -> Unit) {
    val parent = if (enabled) shape.level else null
    CompositionLocalProvider(LocalParentCardLevel provides parent, content = content)
}

/** 显式层级只用于需要脱离上层的独立边界。 */
@Composable
fun rememberCardShape(level: CardLevel? = null): AdaptiveCardShape =
    resolvedCardShape(level ?: childCardLevel(LocalParentCardLevel.current))

/** 独立缩略图没有外卡时仍使用内层半径。 */
@Composable
fun rememberMediaCardShape(): AdaptiveCardShape =
    resolvedCardShape(childCardLevel(LocalParentCardLevel.current, media = true))

@Composable
private fun resolvedCardShape(level: CardLevel): AdaptiveCardShape {
    val base = teakContainerRadius()
    return remember(base, level) { AdaptiveCardShape(base, level) }
}

class AdaptiveCardShape internal constructor(
    private val base: Dp,
    internal val level: CardLevel,
) : Shape {
    private fun radius(width: Float, height: Float, density: Density): Float =
        cardRadiusDp(base.value, width / density.density, height / density.density, level)

    internal fun radius(size: IntSize, density: Density): Float =
        radius(size.width.toFloat(), size.height.toFloat(), density)

    /** 转场在点击时读完整尺寸，屏幕坐标仍由原锚点负责。 */
    fun radiusPx(coordinates: LayoutCoordinates?, density: Density): Float {
        val size = coordinates?.takeIf { it.isAttached }?.size ?: return 0f
        return radius(size, density) * density.density
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = radius(size.width, size.height, density).dp
        if (r == 0.dp) return RectangleShape.createOutline(size, layoutDirection, density)
        return UnevenRoundedRectangle(r, r, r, r, RoundedCornerStyle.Continuous)
            .createOutline(size, layoutDirection, density)
    }
}
