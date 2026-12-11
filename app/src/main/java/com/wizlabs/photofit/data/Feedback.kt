package com.wizlabs.photofit.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.wizlabs.photofit.R

/**
 * "Send feedback" (PLAN §10): a mail draft to the Play listing contact, subject "<App> <version> feedback", body pre-filled with the
 * app version, Android version and device model only (no IDs, no logs). Needs no INTERNET. No mail app: copy the address + toast.
 */
object Feedback {
    const val TO = "blazewizofficial@gmail.com"

    fun subject(appName: String, version: String) = "$appName $version feedback"

    fun body(version: String, androidVersion: String, device: String) =
        "\n\n---\nApp version: $version\nAndroid: $androidVersion\nDevice: $device\n"

    fun intent(appName: String, version: String, androidVersion: String, device: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(TO))
            putExtra(Intent.EXTRA_SUBJECT, subject(appName, version))
            putExtra(Intent.EXTRA_TEXT, body(version, androidVersion, device))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun send(ctx: Context) {
        val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
        val i = intent(ctx.getString(R.string.app_full_name), version, android.os.Build.VERSION.RELEASE ?: "", "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
        try { ctx.startActivity(i) } catch (e: Exception) {
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText("email", TO))
            Toast.makeText(ctx, ctx.getString(R.string.feedback_copied, TO), Toast.LENGTH_LONG).show()
        }
    }

    /** Rate: the Play app first, the web page if there is no Play app. */
    fun rate(ctx: Context) {
        val pkg = ctx.packageName
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }
}
