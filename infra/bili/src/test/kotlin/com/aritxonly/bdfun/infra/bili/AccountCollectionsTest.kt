package com.aritxonly.bdfun.infra.bili

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AccountCollectionsTest {
    @Test fun groupingPreservesSpecialAndOmitsDefault() {
        val settings = followSettings(JSONObject("""{"tag":[-10,0,7,7],"special":1}"""))
        assertTrue(settings.special)
        assertEquals(setOf(-10L, 7L), settings.groupIds)
        assertEquals("-10,9", groupIdsField(settings.groupIds - 7L + 9L))
    }

    @Test fun clearingAllGroupsUsesDefault() {
        assertEquals("0", groupIdsField(followSettings(JSONObject("""{"tag":null}""")).groupIds))
        assertEquals("0", groupIdsField(setOf(0L)))
    }
}
