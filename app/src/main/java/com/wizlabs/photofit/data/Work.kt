package com.wizlabs.photofit.data

import android.graphics.Bitmap
import android.net.Uri
import com.wizlabs.photofit.engine.Render

/** In-memory hand-off between Editor and Result (bitmaps don't belong in navigation state). */
object Work {
    var preset: Preset? = null
    var partIndex: Int = 0
    var sourceUri: Uri? = null
    var source: Bitmap? = null
    /** Exact-size image after crop / background / strip, before encoding (re-encoded by Smaller/Bigger). */
    var rendered: Bitmap? = null
    var output: Render.Output? = null
    var savedUri: Uri? = null
    /** Something the Result screen should tell the user (e.g. background not changed). */
    var notice: String? = null
    /** Face box in source-bitmap pixels when FaceFinder ran, and the head/crop-height share at export (for the Face-size check). */
    var face: com.wizlabs.photofit.engine.RectF4? = null
    var headRatio: Float? = null

    /** Crop restored by "Continue" on Home; the Editor takes it once. */
    var resumeCrop: com.wizlabs.photofit.engine.CropState? = null

    val part: Part? get() = preset?.parts?.getOrNull(partIndex)

    /** One finished part of a "Make both" run. It owns its bitmap (Work.clearImages no longer touches it). */
    class PairItem(val partIndex: Int, val part: Part, var output: Render.Output, val rendered: Bitmap, var savedUri: Uri? = null, val headRatio: Float? = null)

    /** "Make both": the parts to make in order, the finished ones, and where we are. */
    var pairOrder: List<Int> = emptyList()
    var pairStep: Int = 0
    val pairItems = ArrayList<PairItem>()
    val pairActive: Boolean get() = pairOrder.isNotEmpty()

    fun beginPair(p: Preset, order: List<Int>) {
        endPair(); clearImages(); preset = p; pairOrder = order; pairStep = 0; partIndex = order.first()
    }

    /** Moves the finished Editor result into the pair list; returns true when another part is still to do. */
    fun stashPairItem(): Boolean {
        val p = part; val o = output; val r = rendered
        if (p != null && o != null && r != null) { pairItems += PairItem(partIndex, p, o, r, savedUri, headRatio); rendered = null; output = null; savedUri = null }
        source?.recycle(); source = null
        pairStep++
        return pairStep < pairOrder.size
    }

    fun endPair() {
        pairItems.forEach { runCatching { it.rendered.recycle() } }
        pairItems.clear(); pairOrder = emptyList(); pairStep = 0
    }

    fun clearImages() { face = null; headRatio = null; source?.recycle(); source = null; rendered?.recycle(); rendered = null; output = null; savedUri = null }
}
