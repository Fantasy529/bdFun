package com.aritxonly.bdfun.di

import com.aritxonly.bdfun.core.domain.LauncherIconModes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LauncherIconTest {
    @Test fun systemUsesDefaultEntryAndManualModesUseStableAlias() {
        assertNull(launcherAliasName("system"))
        assertEquals("com.aritxonly.bdfun.LauncherPink", launcherAliasName("pink"))
        assertEquals("com.aritxonly.bdfun.LauncherBlue", launcherAliasName("blue"))
        assertEquals("com.aritxonly.bdfun.LauncherOrange", launcherAliasName("orange"))
        assertEquals("com.aritxonly.bdfun.LauncherGreen", launcherAliasName("green"))
        assertEquals("com.aritxonly.bdfun.LauncherLegacy", launcherAliasName("legacy"))
        assertNull(launcherAliasName("LauncherSystem"))
    }

    @Test fun unknownOrMissingModeFallsBackToSystem() {
        assertEquals(LauncherIconModes.SYSTEM, LauncherIconModes.normalize(null))
        assertEquals(LauncherIconModes.SYSTEM, LauncherIconModes.normalize(""))
        assertEquals(LauncherIconModes.SYSTEM, LauncherIconModes.normalize("unknown"))
        assertEquals(LauncherIconModes.LEGACY, LauncherIconModes.normalize("legacy"))
    }
}
