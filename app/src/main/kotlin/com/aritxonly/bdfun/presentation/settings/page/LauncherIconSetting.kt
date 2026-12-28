package com.aritxonly.bdfun.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.R
import com.aritxonly.bdfun.core.model.settings.Setting
import com.aritxonly.bdfun.core.model.settings.SettingValue
import com.aritxonly.bdfun.feature.settings.application.IndexedSettingsStateHolder
import com.aritxonly.teakui.settings.TeakNavigationPreference
import com.aritxonly.teakui.settings.TeakSettingsValueRow

/** 桌面图标是独立偏好：单选项带预览，与色彩风格无关。 */
@Composable
internal fun LauncherIconSetting(
    entry: Setting,
    value: SettingValue,
    runtime: SettingsPageRuntime,
    controller: IndexedSettingsStateHolder,
) {
    val current = (value as? SettingValue.Text)?.value
        ?: (entry.default as? SettingValue.Text)?.value
        ?: "system"
    val selectedTitle = entry.options
        .firstOrNull { (it.value as? SettingValue.Text)?.value == current }?.title.orEmpty()
    Column {
        TeakSettingsValueRow(entry.title, selectedTitle)
        entry.options.forEach { option ->
            val mode = (option.value as? SettingValue.Text)?.value ?: return@forEach
            TeakNavigationPreference(
                title = option.title,
                selected = mode == current,
                summary = if (mode == "system") entry.subtitle else null,
                startAction = { LauncherIconPreview(mode) },
                onClick = { updateIndexedSetting(controller, runtime, entry.prefName, option.value) },
            )
        }
    }
}

@Composable
private fun LauncherIconPreview(mode: String) {
    val icon = when (mode) {
        "blue" -> R.mipmap.ic_launcher_blue
        "orange" -> R.mipmap.ic_launcher_orange
        "green" -> R.mipmap.ic_launcher_green
        "legacy" -> R.mipmap.ic_launcher_legacy
        else -> R.mipmap.ic_launcher
    }
    Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(36.dp))
}
