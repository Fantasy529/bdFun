package com.aritxonly.bdfun.presentation.live

import com.aritxonly.bdfun.core.model.live.LiveCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LiveGridCardsTest {
    private fun card(id: Long) = LiveCard(id, "房间 $id", "", "", "")

    @Test fun duplicateRoomsKeepTheFirstCardEvenAcrossPages() {
        val a = card(1967346007L)
        val b = card(9196015L)
        val c = card(3L)
        val first = mergeLiveCards(emptyList(), listOf(a, b, a.copy(title = "重复")))
        assertEquals(listOf(a, b), first)
        assertEquals(listOf(a, b, c), mergeLiveCards(first, listOf(b.copy(title = "重复"), c, c)))
        assertSame(first, mergeLiveCards(first, listOf(a, b)))
    }
}
