package com.aritxonly.bdfun.core.application

import com.aritxonly.bdfun.core.domain.PlaybackCollectionPlan
import com.aritxonly.bdfun.core.domain.collectionOffersAutoContinue
import com.aritxonly.bdfun.core.domain.planCollectionPlayback
import com.aritxonly.bdfun.core.model.playback.PlaybackCollectionSource
import com.aritxonly.bdfun.core.model.video.VideoItem

/** 所有来源列表进入视频页前都必须经过这里，避免界面各自维护队列清理规则。 */
class PlaybackEntryService(
    private val queue: PlaybackQueueStateHolder,
    private val localCollection: LocalVideoCollectionStateHolder,
) {
    /** 只准备播放队列；预览卡、最近点赞等入口不创建本地合集。 */
    fun prepareQueue(
        source: PlaybackCollectionSource,
        items: List<VideoItem>,
        bvid: String,
        title: String = "",
        autoContinue: Boolean = true,
    ) = prepare(source, items, bvid, title, autoContinue, withLocalCollection = false)

    /** 来源页整批进入时同时维护本地合集，收藏夹/稍后再看仍可走合集选集。 */
    fun prepareCollection(
        source: PlaybackCollectionSource,
        items: List<VideoItem>,
        bvid: String,
        title: String,
        autoContinue: Boolean = true,
    ) = prepare(source, items, bvid, title, autoContinue, withLocalCollection = true)

    private fun prepare(
        source: PlaybackCollectionSource,
        items: List<VideoItem>,
        bvid: String,
        title: String,
        autoContinue: Boolean,
        withLocalCollection: Boolean,
    ) {
        when (val plan = planCollectionPlayback(source, autoContinue)) {
            PlaybackCollectionPlan.Standalone -> {
                queue.clear()
                localCollection.clear()
            }

            is PlaybackCollectionPlan.Queue -> {
                queue.set(items, bvid, title, plan.autoContinue)
                if (withLocalCollection && title.isNotEmpty()) localCollection.set(bvid, items, title)
            }
        }
    }
}

fun playbackCollectionAllowsAutoContinue(source: PlaybackCollectionSource): Boolean =
    collectionOffersAutoContinue(source)
