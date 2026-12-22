package com.wizlabs.photofit

import com.wizlabs.photofit.data.ImgFormat
import com.wizlabs.photofit.data.IntSz
import com.wizlabs.photofit.data.LastCustom
import com.wizlabs.photofit.data.LenUnit
import com.wizlabs.photofit.data.Part
import com.wizlabs.photofit.data.PartKind
import com.wizlabs.photofit.data.SizeSpec
import com.wizlabs.photofit.data.resolveRecents
import com.wizlabs.photofit.ui.components.Bidi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Release15Test {
    @Test fun staleRecentIdsAreDropped() {
        val known = mapOf("a" to 1, "b" to 2)
        assertEquals(listOf(1, 2), resolveRecents(listOf("a", "gone", "b", "")) { known[it] })
        assertEquals(emptyList<Int>(), resolveRecents(listOf("x")) { known[it] })
        assertEquals(emptyList<Int>(), resolveRecents(listOf("a")) { error("boom") })
    }

    @Test fun lastCustomRoundTrips() {
        val px = Part(PartKind.PHOTO, "Photo", SizeSpec(px = IntSz(200, 230), dpi = 200), 20, 50, ImgFormat.JPG)
        val back = LastCustom.decode(LastCustom.encode(px))!!
        assertEquals(IntSz(200, 230), back.size.px); assertEquals(20, back.kbMin); assertEquals(50, back.kbMax); assertEquals(ImgFormat.JPG, back.format)
        val phys = Part(PartKind.POSTCARD, "x", SizeSpec(phys = 10.2f to 15.2f, unit = LenUnit.CM, dpi = 150), null, 200, ImgFormat.PNG)
        val b2 = LastCustom.decode(LastCustom.encode(phys))!!
        assertEquals(10.2f to 15.2f, b2.size.phys); assertEquals(LenUnit.CM, b2.size.unit); assertNull(b2.kbMin); assertEquals(200, b2.kbMax)
    }

    @Test fun lastCustomIgnoresGarbage() {
        assertNull(LastCustom.decode(null)); assertNull(LastCustom.decode("")); assertNull(LastCustom.decode("a|b")); assertNull(LastCustom.decode("PHOTO|zzz:1:2|200|||JPG"))
    }

    @Test fun bidiIsolatesNumberUnitTokens() {
        val s = Bidi.isolate("يناسب: 200 × 230 px، 20–50 KB")
        assertTrue(s.contains("\u2066200 × 230 px\u2069")); assertTrue(s.contains("\u206620–50 KB\u2069"))
        assertEquals(s, Bidi.isolate(s))            // idempotent
        assertEquals("Hello", Bidi.isolate("Hello")); assertEquals("", Bidi.isolate(""))
    }
}
