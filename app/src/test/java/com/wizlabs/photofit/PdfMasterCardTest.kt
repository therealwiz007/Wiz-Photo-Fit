package com.wizlabs.photofit

import com.wizlabs.photofit.data.IdPresets
import com.wizlabs.photofit.ui.family.PdfMasterPromo
import com.wizlabs.photofit.ui.family.WizFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfMasterCardTest {
    @Test fun shownOnlyWhileAllowed() {
        assertTrue(PdfMasterPromo.allowed(dismissed = false, views = 4, installed = false))
        assertFalse(PdfMasterPromo.allowed(dismissed = true, views = 0, installed = false))
        assertFalse(PdfMasterPromo.allowed(dismissed = false, views = 5, installed = false))
        assertFalse(PdfMasterPromo.allowed(dismissed = false, views = 0, installed = true))
    }

    @Test fun passportPhotosAreLeftOut() {
        assertFalse(PdfMasterPromo.fits(null))
        IdPresets.all.forEach { assertFalse(PdfMasterPromo.fits(it)) }
    }

    @Test fun referrerIsEncoded() {
        assertEquals("market://details?id=a.b&referrer=utm_source%3Dphotofit%26utm_medium%3Dresult_card",
            WizFamily.marketUri("a.b", "utm_source=photofit&utm_medium=result_card"))
        assertEquals("market://details?id=a.b", WizFamily.marketUri("a.b"))
    }
}
