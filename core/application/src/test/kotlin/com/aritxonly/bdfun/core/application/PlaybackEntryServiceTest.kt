package com.aritxonly.bdfun.core.application

import com.aritxonly.bdfun.core.model.playback.PlaybackCollectionSource
import com.aritxonly.bdfun.core.model.video.VideoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackEntryServiceTest {
    private val queue = PlaybackQueueStateHolder()
    private val localCollection = LocalVideoCollectionStateHolder()
    private val service = PlaybackEntryService(queue, localCollection)
    private val items = listOf(video("a"), video("b"), video("c"))

    @Test fun historyClearsPreviousQueueAndLocalCollection() {
        service.prepareCollection(PlaybackCollectionSource.Favorites, items, "a", "收藏")
        service.prepareQueue(PlaybackCollectionSource.History, items, "b", autoContinue = true)

        assertTrue(queue.state.value.items.isEmpty())
        assertNull(queue.next())
        assertTrue(localCollection.state.value.items.isEmpty())
        assertFalse(playbackCollectionAllowsAutoContinue(PlaybackCollectionSource.History))
    }

    @Test fun favoriteListKeepsRequestedContinuationAndCollectionContext() {
        service.prepareCollection(PlaybackCollectionSource.Favorites, items, "a", "收藏", autoContinue = false)

        assertEquals("a", queue.state.value.items.first().bvid)
        assertFalse(queue.hasNext())
        assertEquals("收藏", queue.state.value.collectionTitle)
        assertEquals("收藏", localCollection.state.value.title)
        assertEquals(3, localCollection.state.value.items.size)
    }

    @Test fun previewWithoutTitleDoesNotClearUnrelatedLocalCollection() {
        service.prepareCollection(PlaybackCollectionSource.WatchLater, items, "a", "稍后再看")
        queue.clear()
        service.prepareQueue(PlaybackCollectionSource.Likes, items.take(1), "a")

        assertEquals("a", queue.state.value.items.single().bvid)
        assertTrue(queue.state.value.autoContinue)
        assertEquals("稍后再看", localCollection.state.value.title)
    }

    private fun video(id: String) = VideoItem(id, 1, id, "", "", "", 0, 0, 0, 0, 0)
}
