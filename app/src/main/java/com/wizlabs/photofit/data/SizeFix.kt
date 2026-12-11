package com.wizlabs.photofit.data

import com.wizlabs.photofit.engine.Units

/**
 * "Fix a size error": the student types what the portal asked for and gets a temporary preset (never saved unless
 * they choose "Save as preset"). Pure Kotlin so the cm + dpi -> px mapping and the validation are unit-tested.
 */
object SizeFix {
    const val TEMP_ID = "u-fix"
    const val MAX_PX = 10_000
    const val MAX_KB = 20_000

    enum class Error { NEED_SIZE, SIZE_RANGE, KB_ORDER, KB_RANGE, DPI }

    /** What the sheet collects. Empty KB fields mean "no limit on that side". */
    data class Input(
        val kind: PartKind = PartKind.PHOTO,
        val kbMin: Int? = null, val kbMax: Int? = null,
        val width: Float? = null, val height: Float? = null,
        val unit: LenUnit = LenUnit.PX, val dpi: Int = 200,
        val format: ImgFormat = ImgFormat.JPG,
    )

    sealed interface Result {
        data class Ok(val preset: Preset) : Result
        data class Bad(val error: Error) : Result
    }

    /** Common chips (KB ranges, then pixel sizes) in the order the sheet shows them. */
    val kbChips: List<Pair<Int, Int>> = listOf(10 to 20, 20 to 50, 50 to 100)
    val sizeChips: List<Pair<Int, Int>> = listOf(200 to 230, 140 to 60)

    fun validate(i: Input): Error? {
        val w = i.width; val h = i.height
        if (w == null || h == null || w <= 0f || h <= 0f) return Error.NEED_SIZE
        if (i.dpi !in 50..1200) return Error.DPI
        val px = Units.toPx(w, h, i.unit, i.dpi)
        if (px.w !in 1..MAX_PX || px.h !in 1..MAX_PX) return Error.SIZE_RANGE
        val lo = i.kbMin; val hi = i.kbMax
        if ((lo != null && lo !in 0..MAX_KB) || (hi != null && hi !in 1..MAX_KB)) return Error.KB_RANGE
        if (lo != null && hi != null && lo > hi) return Error.KB_ORDER
        return null
    }

    /** The temporary preset for [i], or the first problem. */
    fun build(i: Input, name: String): Result {
        validate(i)?.let { return Result.Bad(it) }
        val w = i.width!!; val h = i.height!!
        val size = if (i.unit == LenUnit.PX) SizeSpec(px = IntSz(Units.toPx(w, i.unit, i.dpi), Units.toPx(h, i.unit, i.dpi)), dpi = i.dpi)
        else SizeSpec(phys = w to h, unit = i.unit, dpi = i.dpi)
        val part = Part(i.kind, i.kind.label, size, i.kbMin?.takeIf { it > 0 }, i.kbMax, format = i.format)
        return Result.Ok(Preset(TEMP_ID, "mine", name, listOf(part), Confidence.USER, mine = true))
    }
}
