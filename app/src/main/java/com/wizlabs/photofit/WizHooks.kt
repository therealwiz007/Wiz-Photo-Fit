package com.wizlabs.photofit

import android.app.Activity
import android.content.Context
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.update.UpdatePalette
import com.wizlabs.update.WizReview
import com.wizlabs.update.WizUpdate

/** Screen state read outside Compose (set from the app composable). */
internal object PhotoFitUi {
    /** True unless the calm Home screen is showing: the update card appears on Home only, never in the Editor, Result or a sheet (PLAN §10). */
    @Volatile var busy = false
    /** Set by MainActivity: hides the update card when the user leaves Home. */
    @Volatile var hideCard: (() -> Unit)? = null
}

/** Non-blocking Play update card (flexible, always dismissible), coloured from this app's tokens. */
internal fun createWizUpdate(activity: Activity): WizUpdate = WizUpdate(activity, object : WizUpdate.Host {
    override fun palette() = UpdatePalette(Wiz.Panel.toArgb(), Wiz.Line.toArgb(), Wiz.Text.toArgb(), Wiz.Muted.toArgb(), Wiz.Accent.toArgb(), Wiz.OnAccent.toArgb(), 18)
    override fun mayPromptNow(): Boolean {
        if (PhotoFitUi.busy) return false
        val i = activity.window.decorView.rootWindowInsets
        return !(i != null && android.os.Build.VERSION.SDK_INT >= 30 && i.isVisible(android.view.WindowInsets.Type.ime()))
    }
    override fun appName() = activity.getString(R.string.app_full_name)
    override fun restartNote(): String? = null
    /** Keeps the card and the restart bar clear of the bottom of Home (tiles end well above it). */
    override fun barBottomOffsetPx() = (16 * activity.resources.displayMetrics.density).toInt()
}, BuildConfig.DEBUG)

/** Rating prompt (PLAN §10, now-and-then tier N = 2): the success moment is "a Save completed". Play decides whether the sheet shows. */
internal object SaveMoment {
    const val MIN_EVENTS = 2
    const val MIN_ACTIVE_DAYS = 3

    /** Call from a coroutine right after the save animation; waits ~600 ms, never with the update card in the same process. */
    suspend fun report(activity: Activity?) {
        val a = activity ?: return
        WizReview.event(a, "saved")
        kotlinx.coroutines.delay(600)
        WizReview.maybeAsk(a, MIN_EVENTS, MIN_ACTIVE_DAYS, WizUpdate.wasShownThisProcess(), BuildConfig.DEBUG)
    }
}

/** The Activity behind a Compose context (null in previews). */
internal fun android.content.Context.findActivity(): Activity? {
    var c: android.content.Context = this
    while (c is android.content.ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

/** Dynamic shortcut for the last exam the user worked on (long-press the launcher icon). */
object LastExamShortcut {
    fun update(ctx: Context, presetId: String, label: String) {
        runCatching {
            val i = android.content.Intent(android.content.Intent.ACTION_VIEW).setClassName(ctx, MainActivity::class.java.name)
                .putExtra(MainActivity.EXTRA_ROUTE, "exam:$presetId")
            val sc = androidx.core.content.pm.ShortcutInfoCompat.Builder(ctx, "last_exam")
                .setShortLabel(label.take(24)).setLongLabel(label.take(40))
                .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(ctx, R.mipmap.ic_launcher))
                .setIntent(i).build()
            androidx.core.content.pm.ShortcutManagerCompat.pushDynamicShortcut(ctx, sc)
        }
    }
}
