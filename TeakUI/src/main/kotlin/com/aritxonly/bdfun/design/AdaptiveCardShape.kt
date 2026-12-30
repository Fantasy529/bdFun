package com.aritxonly.bdfun.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.aritxonly.teakui.teakContainerRadius
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.UnevenRoundedRectangle

/** 有父卡时沿可见边界递进，独立缩略图可直接指定 Inner。 */
@Composable
fun rememberCardShape(
    defaultRadius: Dp = 22.dp,
    level: CardLevel = CardLevel.Outer,
    parent: CardParent? = null,
): AdaptiveCardShape {
    val base = teakContainerRadius(defaultRadius)
    val effectiveLevel = parent?.childLevel ?: level
    return remember(base, effectiveLevel, parent) { AdaptiveCardShape(base, effectiveLevel, parent) }
}

class AdaptiveCardShape internal constructor(
    private val base: Dp,
    internal val level: CardLevel,
    private val parent: CardParent?,
    private val parentRadius: Float? = null,
) : Shape {
    private fun radius(width: Float, height: Float, density: Density): Float =
        cardRadiusDp(base.value, width / density.density, height / density.density, level,
            parent?.radius(density) ?: parentRadius)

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

    internal fun forLayer(density: Density): AdaptiveCardShape =
        if (parent == null) this else AdaptiveCardShape(base, level, null, parent.radius(density))
}

/** 仅有独立子卡的容器需要记录尺寸。子层只在图层更新时读取，不订阅滚动位置。 */
class CardParent internal constructor(private val shape: AdaptiveCardShape) {
    internal val childLevel = shape.level.child
    private var size by mutableStateOf(IntSize.Zero)
    val modifier: Modifier = Modifier.onSizeChanged { size = it }

    internal fun radius(density: Density): Float = shape.radius(size, density)
}

@Composable
fun rememberCardParent(shape: AdaptiveCardShape): CardParent = remember(shape) { CardParent(shape) }

/** 父卡单独改高时也要更新子轮廓，不能只等子卡自身重新测量。 */
fun Modifier.clipCard(card: AdaptiveCardShape): Modifier = graphicsLayer {
    shape = card.forLayer(this)
    clip = true
}
