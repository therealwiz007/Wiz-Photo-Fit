package com.wizlabs.photofit.ui.components

import android.content.Context
import androidx.annotation.StringRes
import com.wizlabs.photofit.R
import com.wizlabs.photofit.data.Confidence
import com.wizlabs.photofit.data.Part
import com.wizlabs.photofit.data.PartKind
import com.wizlabs.photofit.data.PresetGroup
import com.wizlabs.photofit.engine.Check
import com.wizlabs.photofit.engine.PeakLine
import com.wizlabs.photofit.engine.SnipBrain
import com.wizlabs.photofit.engine.SnipEvent

/**
 * String lookup for code that is not a composable (spec lines, check texts, share text). Set once in MainActivity.
 * An activity is recreated on a language change, so the text always follows the phone's current language.
 */
object S {
    @Volatile private var app: Context? = null
    fun init(c: Context) { app = c.applicationContext }
    fun t(@StringRes id: Int, vararg a: Any): String = Bidi.isolate(app?.getString(id, *a) ?: "")
    fun plural(id: Int, n: Int, vararg a: Any): String = app?.resources?.getQuantityString(id, n, *a) ?: ""
}

fun kindRes(k: PartKind): Int = when (k) {
    PartKind.PHOTO -> R.string.kind_photo; PartKind.SIGNATURE -> R.string.kind_signature; PartKind.THUMB -> R.string.kind_thumb
    PartKind.DECLARATION -> R.string.kind_declaration; PartKind.PARENT_SIGNATURE -> R.string.kind_parent_signature
    PartKind.POSTCARD -> R.string.kind_postcard; PartKind.EXTRA -> R.string.kind_extra
}

/** The part's name in the phone's language; a custom label the user typed stays as typed. */
fun partLabel(p: Part): String = if (p.label == p.kind.label) S.t(kindRes(p.kind)) else p.label

fun groupLabel(g: PresetGroup): String = when (g.id) {
    "school" -> S.t(R.string.group_school); "entrance" -> S.t(R.string.group_entrance); "medical" -> S.t(R.string.group_medical)
    "agri" -> S.t(R.string.group_agri); "nta" -> S.t(R.string.group_nta); "graduate" -> S.t(R.string.group_graduate)
    "ssc" -> S.t(R.string.group_ssc); "upsc" -> S.t(R.string.group_upsc); "railway" -> S.t(R.string.group_railway)
    "bank" -> S.t(R.string.group_bank); "state" -> S.t(R.string.group_state); "defence" -> S.t(R.string.group_defence)
    "docs" -> S.t(R.string.group_docs); "id" -> S.t(R.string.group_id); "mine" -> S.t(R.string.group_mine)
    else -> g.label
}

fun confidenceLabel(c: Confidence): String = S.t(when (c) {
    Confidence.HIGH -> R.string.conf_high; Confidence.MEDIUM -> R.string.conf_medium
    Confidence.LOW -> R.string.conf_low; Confidence.USER -> R.string.conf_user
})

/** "20–50 KB", "up to 50 KB", "at least 20 KB", "any KB" in the phone's language. */
fun kbRange(kbMin: Int?, kbMax: Int?): String = when {
    kbMin != null && kbMax != null -> S.t(R.string.kb_range, kbMin, kbMax)
    kbMax != null -> S.t(R.string.kb_upto, kbMax)
    kbMin != null -> S.t(R.string.kb_atleast, kbMin)
    else -> S.t(R.string.kb_any)
}

/** A [Check] shown in the phone's language: (name, detail, fix). */
fun Check.texts(): Triple<String, String, String?> {
    val a = args
    return when (code) {
        "dimensions" -> Triple(S.t(R.string.chk_dimensions), S.t(R.string.chk_dim_detail, a[0], a[1], a[2], a[3]), fixCode?.let { S.t(R.string.chk_dim_fix) })
        "filesize" -> {
            val need = when (a[1]) { "range" -> S.t(R.string.kb_range, a[2], a[3]); "upto" -> S.t(R.string.kb_upto, a[3]); "atleast" -> S.t(R.string.kb_atleast, a[2]); else -> S.t(R.string.size_any) }
            Triple(S.t(R.string.chk_filesize), S.t(R.string.chk_size_detail, a[0], need), when (fixCode) { "smaller" -> S.t(R.string.chk_tap_smaller); "bigger" -> S.t(R.string.chk_tap_bigger); else -> null })
        }
        "format" -> Triple(S.t(R.string.chk_format), S.t(R.string.chk_format_detail, a[0], a[1]), fixCode?.let { S.t(R.string.chk_format_fix, a[1]) })
        "resolution" -> Triple(S.t(R.string.chk_resolution), S.t(R.string.chk_dpi_detail, a[0], a[1]), fixCode?.let { S.t(R.string.chk_dpi_fix) })
        "background" -> Triple(S.t(R.string.chk_background), S.t(if (a[0] == "white") R.string.chk_bg_white else R.string.chk_bg_light), fixCode?.let { S.t(R.string.chk_bg_fix) })
        "facesize" -> Triple(S.t(R.string.chk_face), S.t(R.string.chk_face_detail, a[0], a[1]), fixCode?.let { S.t(R.string.chk_face_fix) })
        else -> Triple(name, detail, fix)
    }
}

/** What Snip says, in the phone's language (the English lines in SnipBrain are the tested source). */
fun snipLine(e: SnipEvent): String = when (e) {
    SnipEvent.FirstRun -> S.t(R.string.snip_first_run)
    is SnipEvent.SearchFound -> if (e.count == 1) S.t(R.string.snip_found_one) else S.t(R.string.snip_found_many, e.count.coerceAtMost(99))
    SnipEvent.SearchNoResults -> S.t(R.string.snip_no_results)
    is SnipEvent.ModelDownloading -> S.t(R.string.snip_model_downloading, e.percent.coerceIn(0, 100))
    SnipEvent.ModelUnavailable -> S.t(R.string.snip_model_unavailable)
    is SnipEvent.AllChecksPass -> S.t(R.string.snip_fits, e.widthPx, e.heightPx, e.kb)
    is SnipEvent.ChecksFail -> S.plural(R.plurals.snip_checks_fail, e.failed, e.failed)
    SnipEvent.Saved -> S.t(R.string.snip_saved)
    SnipEvent.SavedEmpty -> S.t(R.string.snip_saved_empty)
    is SnipEvent.PairSaved -> PeakLine.build(S.t(R.string.snip_peak, "%s"), e.exam)
    SnipEvent.PairAlmost -> S.t(R.string.snip_almost)
    SnipEvent.SizeFixOpened -> S.t(R.string.snip_size_fix)
    SnipEvent.ResumeOffer -> S.t(R.string.snip_resume)
    is SnipEvent.Clock -> if (SnipBrain.isLateNight(e.hour)) S.t(R.string.snip_late_night) else ""
}
