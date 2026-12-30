package com.aritxonly.bdfun.design

import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** 只计独立可见的边界，贴边封面直接沿用外卡的裁剪。 */
enum class CardLevel(internal val factor: Float) {
    Outer(1f),
    Inner(0.8f),
    Nested(0.64f);

    internal val child: CardLevel get() = if (this == Outer) Inner else Nested
}

/** 使用完整布局尺寸（dp），避免滚动时随可见区域改变圆角。 */
internal fun cardRadiusDp(
    base: Float,
    width: Float,
    height: Float,
    level: CardLevel,
    parentRadius: Float? = null,
): Float {
    val short = minOf(width, height)
    if (!short.isFinite() || short <= 0f || !base.isFinite() || base <= 0f) return 0f
    val scaled = base * level.factor * sqrt((short / 256f).coerceAtMost(1f))
    val limit = minOf(short / 6f, parentRadius?.times(0.8f) ?: Float.POSITIVE_INFINITY)
    // 半径就近取半个 dp，硬上限向下取整，不能因舍入越过父级。
    return minOf((scaled * 2).roundToInt() / 2f, floor(limit * 2) / 2f).coerceAtLeast(0f)
}
