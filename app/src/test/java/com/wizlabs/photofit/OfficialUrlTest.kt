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

    /** Play "government information" policy: every stock exam preset points to the specific official notice it was read from. */
    private val officialHosts = setOf("cdnbbsr.s3waas.gov.in", "ugcnet.nta.ac.in", "gate2026.iitg.ac.in", "upsconline.nic.in", "ssc.gov.in", "wbjeeb.in", "mpsconline.gov.in")

    @Test fun everyStockPresetHasASpecificOfficialNoticeUrl() {
        val b = bundle()
        assertEquals(10, b.presets.size)
        for (p in b.presets) {
            if (p.id == "custom") { assertNull(p.id, p.officialUrl); continue }
            val u = p.officialUrl
            assertTrue("${p.id} needs https officialUrl", u != null && Regex("^https://[a-z0-9.-]+\\.[a-z]{2,}/\\S+$").matches(u))
            assertTrue("${p.id} host not on the official allow-list: $u", java.net.URI(u!!).host in officialHosts)
            assertTrue("${p.id} must carry its checked date", p.remarks?.contains("Checked 2026-") == true)
        }
    }

    @Test fun noThirdPartySourcesAnywhere() {
        for (p in bundle().presets) assertTrue("${p.id} still has third-party sources", p.sources.isEmpty())
    }

    @Test fun hostIsShownWithoutSchemeOrWww() {
        assertEquals("upsc.gov.in", officialHost("https://upsc.gov.in/"))
        assertEquals("pan.utiitsl.com", officialHost("https://www.pan.utiitsl.com/x?y=1"))
    }

    @Test fun everyIdPresetHasASpecificOfficialPage() {
        for (p in com.wizlabs.photofit.data.IdPresets.all) {
            val u = p.officialUrl
            assertTrue("${p.id} needs an https official page", u != null && u.startsWith("https://") && java.net.URI(u).path.length > 1)
        }
        assertEquals(5, com.wizlabs.photofit.data.IdPresets.all.size)
    }
}
