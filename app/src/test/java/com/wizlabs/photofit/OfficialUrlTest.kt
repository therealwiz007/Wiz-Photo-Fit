package com.wizlabs.photofit

import com.wizlabs.photofit.data.PresetJson
import com.wizlabs.photofit.ui.components.officialHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OfficialUrlTest {
    private fun bundle() = PresetJson.parseBundle(listOf("src/main/assets/presets.json", "app/src/main/assets/presets.json").map(::File).first { it.exists() }.readText())

    @Test fun everyStockPresetHasHttpsOfficialUrl() {
        val b = bundle()
        assertTrue(b.presets.size >= 36)
        for (p in b.presets) {
            if (p.id == "custom" || p.id == "school-generic") assertNull(p.id, p.officialUrl)
            else assertTrue("${p.id} needs https officialUrl", p.officialUrl != null && Regex("^https://[a-z0-9.-]+\\.[a-z]{2,}(/\\S*)?$").matches(p.officialUrl!!))
        }
    }

    @Test fun officialUrlsAreNotTheUnofficialSources() {
        for (p in bundle().presets) assertTrue(p.id, p.officialUrl == null || p.officialUrl !in p.sources)
    }

    @Test fun hostIsShownWithoutSchemeOrWww() {
        assertEquals("upsc.gov.in", officialHost("https://upsc.gov.in/"))
        assertEquals("pan.utiitsl.com", officialHost("https://www.pan.utiitsl.com/x?y=1"))
    }

    @Test fun idPresetsHaveOfficialUrlExceptStampAndAustralia() {
        for (p in com.wizlabs.photofit.data.IdPresets.all) {
            if (p.id == "id-stamp" || p.id == "id-australia") assertNull(p.id, p.officialUrl)
            else assertTrue("${p.id} needs an https official url", p.officialUrl?.let { it.startsWith("https://") } == true)
        }
    }
}
