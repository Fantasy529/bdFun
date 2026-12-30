package com.aritxonly.bdfun.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import com.aritxonly.teakui.teakContainerRadius
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.UnevenRoundedRectangle

@Composable
fun rememberCardShape(level: CardLevel = CardLevel.Outer): AdaptiveCardShape {
    val base = teakContainerRadius()
    return remember(base, level) { AdaptiveCardShape(base, level) }
}

class AdaptiveCardShape internal constructor(
    private val base: Dp,
    private val level: CardLevel,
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
