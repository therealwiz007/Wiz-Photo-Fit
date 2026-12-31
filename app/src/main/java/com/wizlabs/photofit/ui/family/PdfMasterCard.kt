package com.wizlabs.photofit.ui.family

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.wizlabs.photofit.R
import com.wizlabs.photofit.data.IdPresets
import com.wizlabs.photofit.data.ImgFormat
import com.wizlabs.photofit.data.Preset
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizCard

/** House card for Wiz PDF Master on the two result screens: exam/form users who have just finished. */
object PdfMasterPromo {
    const val PKG = "com.wizlabs.pdfmaster"
    const val MAX_VIEWS = 5
    private const val DISMISSED = "pdfcard_dismissed"
    private const val VIEWS = "pdfcard_views"

    /** Exam and form presets only: not passport/ID photos, not PDF output. */
    fun fits(preset: Preset?): Boolean =
        preset != null && preset.group != IdPresets.GROUP && preset.parts.none { it.format == ImgFormat.PDF }

    fun allowed(dismissed: Boolean, views: Int, installed: Boolean): Boolean = !dismissed && !installed && views < MAX_VIEWS

    private fun prefs(c: Context) = c.getSharedPreferences("photofit", Context.MODE_PRIVATE)
    fun dismissed(c: Context) = prefs(c).getBoolean(DISMISSED, false)
    fun views(c: Context) = prefs(c).getInt(VIEWS, 0)
    fun dismiss(c: Context) = prefs(c).edit().putBoolean(DISMISSED, true).apply()
    fun countView(c: Context) = prefs(c).edit().putInt(VIEWS, views(c) + 1).apply()

    /** Needs the matching <queries> entry in the manifest. */
    fun installed(c: Context) = runCatching { c.packageManager.getPackageInfo(PKG, 0) }.isSuccess
}

/** [medium] tells Play Console which screen the install came from. */
@Composable
fun PdfMasterCard(medium: String, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var installed by remember { mutableStateOf(PdfMasterPromo.installed(ctx)) }
    LifecycleResumeEffect(Unit) { installed = PdfMasterPromo.installed(ctx); onPauseOrDispose { } }
    var closed by remember { mutableStateOf(PdfMasterPromo.dismissed(ctx)) }
    // Read once per visit, so the fifth view does not vanish while it is on screen.
    val views = rememberSaveable { PdfMasterPromo.views(ctx) }
    if (!PdfMasterPromo.allowed(closed, views, installed)) return
    var counted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (!counted) { counted = true; PdfMasterPromo.countView(ctx) } }

    WizCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
            // Labelled so it is never read as part of the form or the official notice above it.
            Text(stringResource(R.string.pdfcard_ad), color = Wiz.Muted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.family_pdf), null, Modifier.padding(top = 14.dp).size(40.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, Wiz.Line, RoundedCornerShape(10.dp)))
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.pdfcard_title), color = Wiz.Text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).padding(top = 14.dp))
                IconButton(onClick = { PdfMasterPromo.dismiss(ctx); closed = true }) {
                    Icon(Icons.Default.Close, stringResource(R.string.pdfcard_close), tint = Wiz.Muted)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.pdfcard_body), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
            GhostButton(stringResource(R.string.pdfcard_button), { WizFamily.open(ctx, PdfMasterPromo.PKG, "utm_source=photofit&utm_medium=$medium") }, Modifier.fillMaxWidth())
        }
    }
}
