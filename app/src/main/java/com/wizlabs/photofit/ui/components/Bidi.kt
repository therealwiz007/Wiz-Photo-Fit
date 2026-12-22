package com.wizlabs.photofit.ui.components

/**
 * Bidi isolate helper (1.5.0): in RTL text (Arabic) a Latin/number run such as "20–50 KB" or "200 × 230 px, 24 KB" can swap order
 * with its neighbours. Every "number + unit" token is wrapped in LRI..PDI so it always reads left-to-right as one piece.
 * Pure Kotlin (unit-tested); harmless in LTR languages.
 */
object Bidi {
    private const val LRI = "\u2066"
    private const val PDI = "\u2069"
    private val token = Regex("\u2066[^\u2069]*\u2069|(?<![\\d.,])\\d+(?:[.,]\\d+)?(?:\\s*[×x–-]\\s*\\d+(?:[.,]\\d+)?)*\\s*(?:px|KB|MB|cm|mm|inch|dpi)\\b")

    fun isolate(s: String): String = if (s.isEmpty()) s else token.replace(s) { if (it.value.startsWith(LRI)) it.value else LRI + it.value + PDI }
}
