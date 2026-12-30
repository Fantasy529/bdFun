package com.aritxonly.bdfun.core.domain

import com.aritxonly.bdfun.core.model.playback.PlaybackCollectionSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackCollectionPolicyTest {
    @Test fun historyNeverBuildsContinuationQueue() {
        assertEquals(
            PlaybackCollectionPlan.Standalone,
            planCollectionPlayback(PlaybackCollectionSource.History, requestedAutoContinue = true),
        )
        assertFalse(collectionOffersAutoContinue(PlaybackCollectionSource.History))
    }

    @Test fun otherSourcesKeepConfiguredContinuationPreference() {
        for (source in listOf(
            PlaybackCollectionSource.Favorites,
            PlaybackCollectionSource.WatchLater,
            PlaybackCollectionSource.Likes,
        )) {
            assertEquals(PlaybackCollectionPlan.Queue(false), planCollectionPlayback(source, false))
            assertEquals(PlaybackCollectionPlan.Queue(true), planCollectionPlayback(source, true))
            assertTrue(collectionOffersAutoContinue(source))
        }
    }
}
