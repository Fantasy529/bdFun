package com.aritxonly.bdfun.ui

import com.aritxonly.bdfun.core.application.PlaybackVideoTrack
import com.aritxonly.bdfun.core.model.video.PlayInfo
import com.aritxonly.bdfun.core.model.video.Quality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActualPlaybackQualityTest {
    private val plain1080 = Quality(80, "1080P", 1920, 1080, "30", "avc1.640028", "a")
    private val highBitrate = Quality(112, "1080P+", 1920, 1080, "30", "hev1.1.6.L150.90", "b")
    private val info = PlayInfo(listOf(plain1080, highBitrate), null, null, 1000, listOf(80, 112))

    @Test fun representationIdSelectsActualTrackLabel() {
        assertEquals("1080P 高码率", actualPlaybackQualityLabel(
            info, PlaybackVideoTrack(id = "112", width = 1920, height = 1080, bitrate = 2_000_000),
        ))
    }

    @Test fun nonQualityFormatIdFallsBackToDimensions() {
        assertEquals("1080P", actualPlaybackQualityLabel(
            info, PlaybackVideoTrack(id = "1", width = 1920, height = 1080, bitrate = 0),
        ))
    }

    @Test fun codecDistinguishesSameResolutionAndUnknownInfoUsesHeight() {
        assertEquals("1080P 高码率", actualPlaybackQualityLabel(
            info, PlaybackVideoTrack(width = 1920, height = 1080, codecs = "hev1.1.6.L150.90"),
        ))
        assertEquals("1080P", actualPlaybackQualityLabel(
            null, PlaybackVideoTrack(width = 1080, height = 1920),
        ))
        assertNull(actualPlaybackQualityLabel(info, null))
        assertNull(actualPlaybackQualityLabel(info, PlaybackVideoTrack()))
    }
}
