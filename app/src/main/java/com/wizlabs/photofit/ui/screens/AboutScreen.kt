package com.wizlabs.photofit.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.wizlabs.photofit.R
import com.wizlabs.photofit.data.Feedback
import com.wizlabs.photofit.engine.Slot
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.NavRow
import com.wizlabs.photofit.ui.components.SectionLabel
import com.wizlabs.photofit.ui.components.SwitchRow
import com.wizlabs.photofit.ui.components.TopBar
import com.wizlabs.photofit.ui.components.TrustStrip
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizCard
import com.wizlabs.photofit.ui.motion.WizSettings
import com.wizlabs.photofit.ui.motion.rememberWizFeel

/** About + Settings: Sounds, Vibration, Show mascot, Rate, Send feedback, More Wiz apps, the policy and the intro. */
@Composable
fun AboutScreen(onBack: () -> Unit, onShowIntro: () -> Unit = {}, onMoreApps: () -> Unit = {}, onPrivacy: () -> Unit = {}) {
    val ctx = LocalContext.current
    val feel = rememberWizFeel()
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "" }
    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(stringResource(R.string.app_full_name), stringResource(R.string.version_by, version), onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            SectionLabel(stringResource(R.string.sound_touch))
            WizCard(Modifier.fillMaxWidth()) {
                Column {
                    SwitchRow(stringResource(R.string.sounds), stringResource(R.string.sounds_sub), WizSettings.sounds, { WizSettings.setSounds(ctx, it); feel.play(if (it) Slot.TOGGLE_ON else Slot.TOGGLE_OFF) })
                    SwitchRow(stringResource(R.string.vibration), null, WizSettings.vibration, { WizSettings.setVibration(ctx, it); feel.play(if (it) Slot.TOGGLE_ON else Slot.TOGGLE_OFF) })
                    SwitchRow(stringResource(R.string.show_mascot), stringResource(R.string.show_mascot_sub), WizSettings.showMascot, { WizSettings.setShowMascot(ctx, it); feel.play(if (it) Slot.TOGGLE_ON else Slot.TOGGLE_OFF) })
                }
            }
            SectionLabel(stringResource(R.string.about))
            WizCard(Modifier.fillMaxWidth()) {
                Column {
                    NavRow(stringResource(R.string.rate_app), null, { Feedback.rate(ctx) })
                    NavRow(stringResource(R.string.send_feedback), stringResource(R.string.send_feedback_sub), { Feedback.send(ctx) })
                    NavRow(stringResource(R.string.more_wiz_apps), stringResource(R.string.more_wiz_sub), onMoreApps)
                    NavRow(stringResource(R.string.privacy_policy), stringResource(R.string.privacy_sub), onPrivacy)
                }
            }
            Spacer(Modifier.height(12.dp))
            GhostButton(stringResource(R.string.show_intro), onShowIntro, Modifier.fillMaxWidth())
            com.wizlabs.photofit.ui.components.Disclaimer(center = true, modifier = Modifier.padding(horizontal = 8.dp).padding(top = 12.dp))
            TrustStrip(Modifier.padding(vertical = 14.dp))
            com.wizlabs.photofit.AdsSetup.AdFreeRow()
        }
        com.wizlabs.photofit.AdsSetup.BannerSlot(com.wizlabs.photofit.AdsSetup.ABOUT)
    }
}

/** The bundled privacy policy (same file as the website copy). No network is used. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(stringResource(R.string.privacy_policy), onBack = onBack)
        AndroidView(
            factory = { c ->
                WebView(c).apply {
                    setBackgroundColor(if (Wiz.dark) 0xFF0E1020.toInt() else 0xFFF7F8FC.toInt())
                    settings.javaScriptEnabled = false
                    settings.allowFileAccess = false
                    settings.blockNetworkLoads = true
                    loadUrl("file:///android_asset/privacy-policy.html")
                }
            },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}
