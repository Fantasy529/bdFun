package com.aritxonly.bdfun.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aritxonly.bdfun.core.model.video.VideoMusic
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun VideoMusicCapsules(music: List<VideoMusic>, slots: VideoDetailTailSlots) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        music.forEach { song ->
            val open = slots.openMusic(song.jumpUrl)
            val color = MiuixTheme.colorScheme.onBackgroundVariant
            val label = "♫ 发现音乐《${song.title}》" + if (song.actor.isBlank()) "" else " · ${song.actor}"
            Box(Modifier.widthIn(max = 320.dp).clip(RoundedCornerShape(50)).background(color.copy(alpha = .08f))
                .then(if (song.jumpUrl.startsWith("https://") || song.jumpUrl.startsWith("http://")) Modifier.clickable(onClick = open) else Modifier)
                .padding(vertical = 7.dp)) {
                Text(label, color = color, fontSize = 13.sp, maxLines = 1,
                    modifier = Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithCache {
                            val edge = 12.dp.toPx().coerceAtMost(size.width / 2)
                            val mask = Brush.horizontalGradient(
                                0f to Color.Transparent, edge / size.width.coerceAtLeast(1f) to Color.Black,
                                1f - edge / size.width.coerceAtLeast(1f) to Color.Black, 1f to Color.Transparent,
                            )
                            onDrawWithContent {
                                drawContent()
                                drawRect(mask, blendMode = BlendMode.DstIn)
                            }
                        }.basicMarquee(iterations = Int.MAX_VALUE).padding(horizontal = 12.dp))
            }
        }
    }
}
