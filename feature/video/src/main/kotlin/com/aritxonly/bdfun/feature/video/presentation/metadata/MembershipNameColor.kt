package com.aritxonly.bdfun.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.aritxonly.bdfun.core.domain.MembershipRepository
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalMembership = staticCompositionLocalOf<MembershipRepository?> { null }

@Composable
fun membershipNameColor(mid: Long, normal: Color, known: Boolean? = null): Color {
    val primary = MiuixTheme.colorScheme.primary
    if (known != null) return if (known) primary else normal
    if (mid <= 0L) return normal
    val repository = LocalMembership.current ?: return normal
    var active by remember(repository, mid) { mutableStateOf(repository.cached(mid)) }
    LaunchedEffect(repository, mid) {
        if (active == null) {
            // 跳过快速滚过的列表项。移出组合时取消等待和排队中的请求。
            delay(250)
            active = repository.isVip(mid)
        }
    }
    return if (active == true) primary else normal
}
