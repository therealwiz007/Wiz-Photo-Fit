package com.wizlabs.photofit

import com.wizlabs.photofit.data.*
import com.wizlabs.photofit.engine.NameDateStrip
import com.wizlabs.photofit.engine.PeakLine
import com.wizlabs.photofit.ui.screens.pairOrderOf
import com.wizlabs.photofit.ui.share.ShareCard
import org.junit.Assert.*
import org.junit.Test

class Release14Test {
    @Test fun sizeFix_pxAndKb() {
        val r = SizeFix.build(SizeFix.Input(kbMin = 20, kbMax = 50, width = 200f, height = 230f), "Portal")
        assertTrue(r is SizeFix.Result.Ok)
        val p = (r as SizeFix.Result.Ok).preset
        assertEquals(SizeFix.TEMP_ID, p.id)
        assertEquals(50, p.parts[0].kbMax)
        assertEquals(20, p.parts[0].kbMin)
    }
    @Test fun sizeFix_validation() {
        assertEquals(SizeFix.Error.NEED_SIZE, SizeFix.validate(SizeFix.Input()))
        assertEquals(SizeFix.Error.KB_ORDER, SizeFix.validate(SizeFix.Input(kbMin = 60, kbMax = 20, width = 100f, height = 100f)))
        assertEquals(SizeFix.Error.DPI, SizeFix.validate(SizeFix.Input(width = 3f, height = 4f, unit = LenUnit.CM, dpi = 10)))
        assertEquals(SizeFix.Error.SIZE_RANGE, SizeFix.validate(SizeFix.Input(width = 20000f, height = 100f)))
        assertNull(SizeFix.validate(SizeFix.Input(width = 3.5f, height = 4.5f, unit = LenUnit.CM, dpi = 200)))
    }
    @Test fun lastJob_roundTrip() {
        val j = LastJob("upsc-cse", 1, "content://media/x|y", 0.1f, -0.2f, 1.5f, 123L)
        assertEquals(j, LastJob.decode(j.encode()))
        assertNull(LastJob.decode("garbage"))
        assertNull(LastJob.decode(null))
    }
    @Test fun stripHeight_shrinksPhoto() {
        assertEquals(230, NameDateStrip.photoHeight(230, false))
        assertTrue(NameDateStrip.photoHeight(230, true) < 230)
    }
    @Test fun peakLine_atMost60() {
        val l = PeakLine.build("Fits %s. You're ready to upload.", "A very long examination name that keeps going and going forever")
        assertTrue(l.length <= 60)
        assertTrue(PeakLine.build("Fits %s. You're ready to upload.", "UPSC").contains("UPSC"))
    }
    @Test fun shareCard_linkHasReferrer() {
        val l = ShareCard.playLink()
        assertTrue(l.contains("referrer=utm_source%3Dshare"))
        assertTrue(l.startsWith("https://play.google.com/store/apps/details?id=com.wizlabs.photofit"))
        assertTrue(ShareCard.shareText("Hi", l).endsWith(l))
        assertTrue(ShareCard.shortExam("x".repeat(80)).length <= 34)
    }
    @Test fun shareMime_singleOrWildcard() {
        assertEquals("image/jpeg", Exporter.shareMime(listOf(ImgFormat.JPG, ImgFormat.JPG)))
        assertEquals("image/*", Exporter.shareMime(listOf(ImgFormat.JPG, ImgFormat.PNG)))
    }
    @Test fun pairOrder_photoThenSignature() {
        val repo = listOf(Part(PartKind.SIGNATURE, "s", SizeSpec(px = IntSz(140, 60)), 10, 20), Part(PartKind.PHOTO, "p", SizeSpec(px = IntSz(200, 230)), 20, 50))
        val p = Preset("t", "mine", "T", repo, Confidence.USER)
        assertEquals(listOf(1, 0), pairOrderOf(p))
        assertNull(pairOrderOf(p.copy(parts = listOf(repo[1]))))
    }
}
