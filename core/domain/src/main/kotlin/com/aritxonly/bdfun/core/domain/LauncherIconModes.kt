package com.aritxonly.bdfun.core.domain

/** 桌面图标模式。system 使用默认入口继承应用图标，交给桌面主题着色。 */
object LauncherIconModes {
    const val SYSTEM = "system"
    const val PINK = "pink"
    const val BLUE = "blue"
    const val ORANGE = "orange"
    const val GREEN = "green"
    const val LEGACY = "legacy"
    val all = listOf(SYSTEM, PINK, BLUE, ORANGE, GREEN, LEGACY)

    fun normalize(value: String?): String = value?.takeIf { it in all } ?: SYSTEM
}
