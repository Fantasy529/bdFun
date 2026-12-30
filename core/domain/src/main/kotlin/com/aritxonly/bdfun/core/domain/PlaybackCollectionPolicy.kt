package com.aritxonly.bdfun.core.domain

import com.aritxonly.bdfun.core.model.playback.PlaybackCollectionSource

/** 从来源列表打开视频时，是否把这批视频建成可连播的来源队列。 */
sealed interface PlaybackCollectionPlan {
    /** 只播放当前视频，并丢弃上一来源遗留的队列。 */
    data object Standalone : PlaybackCollectionPlan

    /** 保留列表上下文；是否继续下一条仍由对应来源的开关决定。 */
    data class Queue(val autoContinue: Boolean) : PlaybackCollectionPlan
}

/**
 * 历史记录只保存“看到了哪里”，不是用户可以连续消费的播放列表。
 * 因此历史永远单条播放，也不提供自动续播开关；其他来源保持原有开关语义。
 */
fun planCollectionPlayback(
    source: PlaybackCollectionSource,
    requestedAutoContinue: Boolean,
): PlaybackCollectionPlan = if (source == PlaybackCollectionSource.History) {
    PlaybackCollectionPlan.Standalone
} else {
    PlaybackCollectionPlan.Queue(requestedAutoContinue)
}

fun collectionOffersAutoContinue(source: PlaybackCollectionSource): Boolean =
    planCollectionPlayback(source, true) is PlaybackCollectionPlan.Queue
