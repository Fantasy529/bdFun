package com.aritxonly.bdfun.di

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.aritxonly.bdfun.core.domain.LauncherIconModes
import com.aritxonly.bdfun.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch

private val launcherAliases = listOf(
    LauncherIconModes.PINK to "com.aritxonly.bdfun.LauncherPink",
    LauncherIconModes.BLUE to "com.aritxonly.bdfun.LauncherBlue",
    LauncherIconModes.ORANGE to "com.aritxonly.bdfun.LauncherOrange",
    LauncherIconModes.GREEN to "com.aritxonly.bdfun.LauncherGreen",
    LauncherIconModes.LEGACY to "com.aritxonly.bdfun.LauncherLegacy",
    // 旧主题按 LauncherSystem 匹配；不再作为可选项，只保留升级清理。
    null to "com.aritxonly.bdfun.LauncherSystem",
)

/** 跟随系统时使用默认入口（TermsActivity），否则返回对应的固定图标别名。 */
internal fun launcherAliasName(mode: String): String? =
    launcherAliases.firstOrNull { it.first == LauncherIconModes.normalize(mode) && it.first != null }?.second

/** 与 Preferences 的显式启用状态一致；DEFAULT 回退到清单声明。 */
internal fun launcherComponentEnabled(
    pm: PackageManager, component: ComponentName, manifestEnabled: Boolean,
): Boolean = when (pm.getComponentEnabledSetting(component)) {
    PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> manifestEnabled
    PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
    else -> false
}

// 部分桌面会移除以旧别名启动的任务。整个应用不可见后才切换，避免打断前台设置页。
internal fun CoroutineScope.observeLauncherIcon(context: Context, settings: SettingsStore) = launch(Dispatchers.Main.immediate) {
    val lifecycle = ProcessLifecycleOwner.get().lifecycle
    val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_STOP) {
            val mode = settings.repository.appearance.launcherIconMode
            launch(Dispatchers.IO) { syncLauncherIcon(context, mode) }
        }
    }
    lifecycle.addObserver(observer)
    try {
        awaitCancellation()
    } finally {
        lifecycle.removeObserver(observer)
    }
}

private fun syncLauncherIcon(context: Context, mode: String) {
    val selected = LauncherIconModes.normalize(mode)
    val pm = context.packageManager
    // 清单相对类名按 namespace 展开，安装包名可能带 .debug 后缀或由 -Ppkg 改写。
    val entries = listOf(
        ComponentName(context, com.aritxonly.bdfun.TermsActivity::class.java) to
            (selected == LauncherIconModes.SYSTEM),
    ) + launcherAliases.map { (aliasMode, className) ->
        ComponentName(context, className) to (aliasMode != null && aliasMode == selected)
    }
    try {
        val changes = entries.mapNotNull { (component, enabled) ->
            val desired = if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            if (pm.getComponentEnabledSetting(component) == desired) null
            else PackageManager.ComponentEnabledSetting(component, desired, PackageManager.DONT_KILL_APP)
        }
        if (changes.isNotEmpty()) pm.setComponentEnabledSettings(changes)
    } catch (error: SecurityException) {
        Log.w("LauncherIcon", "系统拒绝切换桌面图标", error)
    } catch (error: IllegalArgumentException) {
        Log.w("LauncherIcon", "无法切换桌面入口", error)
    }
}
