package com.wizlabs.photofit

import com.wizlabs.photofit.engine.SnipExpression
import com.wizlabs.photofit.engine.FeelPolicy
import com.wizlabs.photofit.engine.Hap
import com.wizlabs.photofit.engine.Slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeelPolicyTest {
    private var t = 1_000_000L
    private val p = FeelPolicy { t }

    @Test fun sameSoundNotWithin120ms() {
        assertTrue(p.allow("success", false)); t += 119; assertFalse(p.allow("success", false)); t += 2; assertTrue(p.allow("success", false))
    }

    @Test fun differentSoundsDoNotBlockEachOther() {
        assertTrue(p.allow("success", false)); assertTrue(p.allow("error", false))
    }

    @Test fun mascotAtMostOncePer600ms() {
        assertTrue(p.allow("mascot_happy", true)); t += 300; assertFalse(p.allow("mascot_surprised", true)); t += 301; assertTrue(p.allow("mascot_surprised", true))
    }

    @Test fun tapsRotateVoices() {
        val seq = (1..3).map { val s = p.tapSlot(); t += 700; s }
        assertEquals(listOf("mascot_voice_1", "mascot_voice_2", "mascot_voice_3"), seq)
    }

    @Test fun fiveTapsInTwoSecondsMakeItDizzy() {
        val seq = (1..5).map { val s = p.tapSlot(); t += 300; s }
        assertEquals("mascot_dizzy", seq.last()); assertTrue(seq.dropLast(1).none { it == "mascot_dizzy" })
    }

    @Test fun slowTapsNeverDizzy() {
        repeat(8) { assertTrue(p.tapSlot() != "mascot_dizzy"); t += 1000 }
    }

    @Test fun signatureOnlyAfterPlayingWithSnip() {
        // A lone tap never plays the signature.
        assertEquals("mascot_voice_1", p.tapSlot())
        t += 40_000
        // Taps spread beyond 30 s never do either.
        assertTrue((1..3).map { val s = p.tapSlot(); t += 15_000; s }.none { it == "mascot_signature" })
        t += 40_000
        val burst = (1..4).map { val s = p.tapSlot(); t += 900; s }
        assertTrue(burst.toString(), "mascot_signature" in burst)
    }

    @Test fun pitchRateStaysInRange() {
        assertEquals(0.94f, p.rate(0.0), 0.0001f); assertEquals(1.06f, p.rate(1.0), 0.0001f); assertTrue(p.rate(0.5) in 0.94f..1.06f)
    }

    @Test fun everySlotHasAFileAndTheTapPoolOfVoicesExists() {
        assertEquals(17, Slot.entries.size)
        assertEquals(Slot.MASCOT_VOICE_2, Slot.byFile("mascot_voice_2"))
        assertTrue(Slot.entries.filter { it.mascot }.all { it.volume == 0.5f }); assertTrue(Slot.entries.filter { !it.mascot && it.file.startsWith("toggle") }.all { it.volume == 0.35f })
    }

    @Test fun emotionsMapToSoundsLikePlan() {
        assertEquals(Slot.MASCOT_HAPPY, Slot.forEmotion(SnipExpression.EXCITED)); assertEquals(Slot.SUCCESS, Slot.forEmotion(SnipExpression.PROUD))
        assertEquals(Slot.MASCOT_SURPRISED, Slot.forEmotion(SnipExpression.SURPRISED)); assertEquals(Slot.MASCOT_WORRIED, Slot.forEmotion(SnipExpression.WORRIED))
        assertEquals(Slot.MASCOT_WORRIED, Slot.forEmotion(SnipExpression.SAD)); assertEquals(Slot.MASCOT_SLEEPY, Slot.forEmotion(SnipExpression.SLEEPY))
        assertNull(Slot.forEmotion(SnipExpression.NEUTRAL))
        // every Snip look has a mapping or is neutral
        assertTrue(SnipExpression.entries.all { it == SnipExpression.NEUTRAL || Slot.forEmotion(it) != null })
    }

    @Test fun everyMainSlotPairsAHaptic() {
        assertEquals(Hap.CLICK, Slot.TOGGLE_ON.haptic); assertEquals(Hap.TICK, Slot.TOGGLE_OFF.haptic); assertEquals(Hap.SUCCESS, Slot.SUCCESS.haptic)
        assertEquals(Hap.REJECT, Slot.ERROR.haptic); assertEquals(Hap.LOW_TICK, Slot.POP.haptic); assertEquals(Hap.LOW_TICK, Slot.DELETE.haptic)
        assertEquals(Hap.CLICK, Slot.FIT_SNAP.haptic); assertEquals(Hap.TICK, Slot.MEASURE_ZIP.haptic)
    }

    @Test fun everySlotHasASoundFile() {
        val raw = java.io.File("src/main/res/raw")
        Slot.entries.forEach { assertTrue(it.file, raw.resolve("sfx_${it.file}.ogg").isFile) }
        assertTrue("pack over 120 KB", raw.listFiles { f -> f.name.startsWith("sfx_") }!!.sumOf { it.length() } <= 120 * 1024)
    }
}
