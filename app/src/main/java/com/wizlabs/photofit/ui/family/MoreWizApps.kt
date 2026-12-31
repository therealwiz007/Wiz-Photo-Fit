package com.wizlabs.photofit.ui.family

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.R
import com.wizlabs.photofit.ui.components.TopBar
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizCard

/** A live Wiz Labs app (house link, not an ad). Photo Fit itself is never listed. */
data class WizApp(val pkg: String, val name: String, @StringRes val line: Int, @DrawableRes val icon: Int)

/** The live Wiz Labs apps, in the order they are shown. Keep in step with WIZAPPS_PUBLISHED.md. */
object WizFamily {
    val apps = listOf(
        WizApp("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel),
        WizApp("com.wizlabs.wizdipcharts", "Wiz Dip Charts", R.string.fam_dip, R.drawable.family_dip),
        WizApp("com.wizlabs.billbox", "Wiz Bill Box", R.string.fam_bill, R.drawable.family_bill),
        WizApp("com.wizlabs.gpscamera", "Wiz GPS Camera", R.string.fam_gpscam, R.drawable.family_gpscam),
        WizApp("com.aashi.mockgps", "Wiz Mock GPS", R.string.fam_mock, R.drawable.family_mock),
        WizApp("com.wizlabs.pdfmaster", "Wiz PDF Master", R.string.fam_pdf, R.drawable.family_pdf),
    )

    fun marketUri(pkg: String, referrer: String? = null) = "market://details?id=$pkg" + ref(referrer)
    fun webUri(pkg: String, referrer: String? = null) = "https://play.google.com/store/apps/details?id=$pkg" + ref(referrer)
    private fun ref(r: String?) = if (r == null) "" else "&referrer=" + java.net.URLEncoder.encode(r, "UTF-8")

    /** Opens the app's Play page: the Play app first, the browser if there is none. */
    fun open(ctx: Context, pkg: String, referrer: String? = null) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(marketUri(pkg, referrer))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri(pkg, referrer))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }
}

/** "More Wiz apps": icon, name, one line, opens Play. No ads on this screen. */
@Composable
fun MoreWizAppsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(stringResource(R.string.more_wiz_apps), stringResource(R.string.more_wiz_sub), onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (a in WizFamily.apps) {
                WizCard(Modifier.fillMaxWidth().clickable { WizFamily.open(ctx, a.pkg) }) {
                    Row(Modifier.heightIn(min = 72.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(a.icon), null, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, Wiz.Line, RoundedCornerShape(12.dp)))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.name, color = Wiz.Text, style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(a.line), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(stringResource(R.string.open_play), color = Wiz.AccentInk, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(Modifier.size(12.dp))
        }
    }
}
