package com.wizlabs.photofit.data

import android.content.Context
import android.net.Uri

/**
 * The last unfinished job, so Home can offer "Continue <exam> photo" (SharedPreferences "photofit", key `last_job`).
 * The source URI keeps a persisted read permission when the picker allows it; an unreadable URI is dropped silently.
 * Never leaves the phone.
 */
data class LastJob(val presetId: String, val part: Int, val uri: String, val cx: Float, val cy: Float, val zoom: Float, val stamp: Long) {
    fun encode(): String = listOf(presetId, part, cx, cy, zoom, stamp, uri).joinToString("|")

    companion object {
        private const val KEY = "last_job"
        private const val DISMISSED = "last_job_dismissed"
        private fun prefs(c: Context) = c.getSharedPreferences("photofit", Context.MODE_PRIVATE)

        /** Round-trip of [encode]; null for anything malformed. The URI is last because it may contain `|`. */
        fun decode(s: String?): LastJob? {
            if (s.isNullOrBlank()) return null
            val a = s.split("|", limit = 7)
            if (a.size < 7) return null
            return runCatching { LastJob(a[0], a[1].toInt(), a[6], a[2].toFloat(), a[3].toFloat(), a[4].toFloat(), a[5].toLong()) }.getOrNull()?.takeIf { it.presetId.isNotEmpty() && it.uri.isNotEmpty() }
        }

        fun load(c: Context): LastJob? = decode(prefs(c).getString(KEY, null))?.takeIf { prefs(c).getLong(DISMISSED, 0L) != it.stamp }

        fun save(c: Context, job: LastJob) {
            runCatching { c.contentResolver.takePersistableUriPermission(Uri.parse(job.uri), android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            prefs(c).edit().putString(KEY, job.encode()).apply()
        }

        fun clear(c: Context) { prefs(c).edit().remove(KEY).apply() }
        fun dismiss(c: Context, job: LastJob) { prefs(c).edit().putLong(DISMISSED, job.stamp).apply() }

        /** True when the URI can still be opened (checked off the main thread). */
        fun readable(c: Context, uri: String): Boolean = runCatching { c.contentResolver.openInputStream(Uri.parse(uri))?.use { true } ?: false }.getOrDefault(false)
    }
}

/** The name the student typed for the name + date strip, remembered on the phone (never shared). */
object StripMemory {
    private fun prefs(c: Context) = c.getSharedPreferences("photofit", Context.MODE_PRIVATE)
    fun name(c: Context): String = prefs(c).getString("strip_name", "") ?: ""
    fun setName(c: Context, v: String) { prefs(c).edit().putString("strip_name", v.take(60)).apply() }
    fun date(c: Context): String? = prefs(c).getString("strip_date", null)
    fun setDate(c: Context, v: String) { prefs(c).edit().putString("strip_date", v.take(12)).apply() }
}
