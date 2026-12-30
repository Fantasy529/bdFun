package com.aritxonly.bdfun.design

import kotlin.math.floor
import kotlin.math.roundToInt

/** 只计独立可见的边界，贴边封面直接沿用外卡的裁剪。 */
enum class CardLevel(internal val factor: Float) {
    Outer(1f),
    Inner(0.8f),
    Nested(0.64f);

    internal val child: CardLevel get() = if (this == Outer) Inner else Nested
}

internal fun childCardLevel(parent: CardLevel?, media: Boolean = false): CardLevel =
    parent?.child ?: if (media) CardLevel.Inner else CardLevel.Outer

/** 同层容器只取主题与层级。极小卡片至少留出短边的五分之一，避免变成胶囊。 */
internal fun cardRadiusDp(base: Float, width: Float, height: Float, level: CardLevel): Float {
    if (!base.isFinite() || !width.isFinite() || !height.isFinite()) return 0f
    val short = minOf(width, height)
    if (short <= 0f || base <= 0f) return 0f
    val target = (base * level.factor * 2).roundToInt() / 2f
    val limit = floor(short * 0.8f) / 2f
    return minOf(target, limit)
}
