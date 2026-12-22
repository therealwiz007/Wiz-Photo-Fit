package com.wizlabs.photofit.data

import android.content.Context

/** Last 5 presets the user opened (ids only, in SharedPreferences, never leaves the phone). */
object Recents {
    private const val KEY = "recent"
    const val MAX = 5
    private fun prefs(c: Context) = c.getSharedPreferences("photofit", Context.MODE_PRIVATE)

    fun load(c: Context): List<String> = prefs(c).getString(KEY, "")!!.split(',').filter { it.isNotBlank() }

    fun push(c: Context, id: String) { prefs(c).edit().putString(KEY, merge(load(c), id).joinToString(",")).apply() }

    /** Pure list logic: [id] first, no duplicates, at most [MAX]. */
    fun merge(old: List<String>, id: String): List<String> = (listOf(id) + old.filter { it != id }).take(MAX)

    fun seenIntro(c: Context) = prefs(c).getBoolean("intro", false)
    fun setSeenIntro(c: Context, v: Boolean = true) { prefs(c).edit().putBoolean("intro", v).apply() }
}

/** Pure helper: drop ids whose preset no longer exists (a stale Recents entry must never crash or show a blank row). */
fun <T : Any> resolveRecents(ids: List<String>, find: (String) -> T?): List<T> = ids.mapNotNull { runCatching { find(it) }.getOrNull() }

/** The last saved custom size, so the next "Make your own size" starts from it. Never leaves the phone. */
object LastCustom {
    private fun prefs(c: Context) = c.getSharedPreferences("photofit", Context.MODE_PRIVATE)

    /** `kind|px:w:h or phys:w:h:unit|dpi|kbMin|kbMax|format` for the first part; null for anything else. */
    fun encode(p: Part): String {
        val s = p.size
        val dim = if (s.phys != null) "phys:${s.phys.first}:${s.phys.second}:${s.unit.name}" else s.px?.let { "px:${it.w}:${it.h}" } ?: "px:200:230"
        return listOf(p.kind.name, dim, s.dpi, p.kbMin ?: "", p.kbMax ?: "", p.format.name).joinToString("|")
    }

    fun decode(s: String?): Part? {
        if (s.isNullOrBlank()) return null
        return runCatching {
            val a = s.split("|")
            if (a.size != 6) return null
            val d = a[1].split(":")
            val size = when (d[0]) {
                "px" -> SizeSpec(px = IntSz(d[1].toInt(), d[2].toInt()), dpi = a[2].toInt())
                "phys" -> SizeSpec(phys = d[1].toFloat() to d[2].toFloat(), unit = LenUnit.valueOf(d[3]), dpi = a[2].toInt())
                else -> return null
            }
            val kind = PartKind.valueOf(a[0])
            Part(kind, kind.label, size, a[3].toIntOrNull(), a[4].toIntOrNull(), ImgFormat.valueOf(a[5]))
        }.getOrNull()
    }

    fun load(c: Context): Part? = decode(prefs(c).getString("last_custom", null))
    fun save(c: Context, p: Part) { prefs(c).edit().putString("last_custom", encode(p)).apply() }
}
