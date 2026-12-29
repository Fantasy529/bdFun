package com.aritxonly.bdfun.feature.home.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeGridFirstFillTest {
    @Test fun sixColumnTabletAddsOneRowPerFrameUntilScrollable() {
        val fill = HomeGridFirstFill(6)
        assertEquals(6, fill.count(25, false))
        fill.advance(25, false)
        assertEquals(12, fill.count(25, false))
        fill.advance(25, false)
        assertEquals(18, fill.count(25, false))
        fill.advance(25, true)
        assertEquals(25, fill.count(25, false))
        assertEquals(49, fill.count(49, false))
    }

    @Test fun lastPartialRowAndSmallResultsAreNeverLost() {
        val fill = HomeGridFirstFill(5)
        assertEquals(0, fill.count(0, false))
        assertEquals(9, fill.count(9, false))
        assertEquals(23, fill.count(23, true))
        fill.advance(13, false)
        assertEquals(10, fill.count(13, false))
        fill.advance(13, false)
        assertEquals(13, fill.count(13, false))
        assertEquals(26, fill.count(26, false))
    }

    @Test fun phonesAndRestoredListsRemainUnbounded() {
        for (columns in 0..3) assertEquals(40, HomeGridFirstFill(columns).count(40, false))
    }
}
