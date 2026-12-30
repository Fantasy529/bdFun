package com.aritxonly.bdfun.design

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CardRadiusTest {
    @Test fun designExamples() {
        assertRadius(22f, 366f, 310f, CardLevel.Outer)
        assertRadius(18.5f, 178f, 182f, CardLevel.Outer)
        assertRadius(15.5f, 342f, 192.375f, CardLevel.Inner)
        assertRadius(10f, 150f, 84.375f, CardLevel.Inner)
        assertRadius(11f, 96f, 96f, CardLevel.Inner)
        assertRadius(9f, 103f, 103f, CardLevel.Nested)
    }

    @Test fun measuredPixelsUseLayoutDensityAndDetachedAnchorIsSquare() {
        val shape = AdaptiveCardShape(22.dp, CardLevel.Inner, null)
        for (scale in 1..4) {
            val density = Density(scale.toFloat())
            assertEquals(10f, shape.radius(IntSize(150 * scale, 84 * scale), density), 0f)
            assertEquals(0f, shape.radiusPx(null, density), 0f)
        }
    }

    @Test fun levelSaturatesAtSecondInset() {
        assertEquals(CardLevel.Inner, CardLevel.Outer.child)
        assertEquals(CardLevel.Nested, CardLevel.Inner.child)
        assertEquals(CardLevel.Nested, CardLevel.Nested.child)
    }

    @Test fun roundingNeverExceedsSizeOrParent() {
        assertEquals(6.5f, cardRadiusDp(36f, 40f, 360f, CardLevel.Inner), 0f)
        assertEquals(9.5f, cardRadiusDp(22f, 330f, 220f, CardLevel.Inner, 12f), 0f)
        assertEquals(0f, cardRadiusDp(22f, 330f, 220f, CardLevel.Inner, 0f), 0f)
    }

    @Test fun zeroAndInvalidBoundsAreSquare() {
        assertEquals(0f, cardRadiusDp(0f, 100f, 100f, CardLevel.Outer), 0f)
        assertEquals(0f, cardRadiusDp(Float.NaN, 100f, 100f, CardLevel.Outer), 0f)
        for (width in listOf(-1f, 0f, Float.NaN)) assertRadius(0f, width, 100f, CardLevel.Inner)
    }

    @Test fun largerCardsAndShallowerLevelsNeverReduceRadius() {
        for (base in listOf(0f, 10f, 22f, 36f)) {
            for (side in 1..600) {
                val s = side.toFloat()
                val radii = CardLevel.entries.map { level ->
                    val radius = cardRadiusDp(base, s, 640f, level)
                    assertEquals(radius, cardRadiusDp(base, 640f, s, level), 0f)
                    assertTrue(radius >= cardRadiusDp(base, s - 1, 640f, level))
                    assertTrue(radius <= s / 6f)
                    assertEquals(0f, radius % 0.5f, 0f)
                    radius
                }
                assertTrue(radii[0] >= radii[1] && radii[1] >= radii[2])
            }
        }
    }

    private fun assertRadius(expected: Float, width: Float, height: Float, level: CardLevel) {
        assertEquals(expected, cardRadiusDp(22f, width, height, level), 0f)
    }
}
