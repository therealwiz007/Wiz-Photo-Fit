package com.wizlabs.photofit.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.R

/** Host part of an official URL, shown as "Official source: <domain>". */
fun officialHost(url: String): String = url.removePrefix("https://").removePrefix("www.").substringBefore('/').substringBefore('?')

private fun open(ctx: android.content.Context, url: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Tappable "Official source: domain" link, at least 48 dp tall. */
@Composable
fun OfficialSourceLink(url: String, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    Text(stringResource(R.string.official_source, officialHost(url)), color = Wiz.AccentInk, style = MaterialTheme.typography.labelLarge,
        modifier = modifier.heightIn(min = 48.dp).clickable { open(ctx, url) }.padding(vertical = 14.dp, horizontal = 4.dp))
}

/** Small "Check the official notice" link for the result screens. */
@Composable
fun CheckOfficialLink(url: String, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    Text(stringResource(R.string.check_official), color = Wiz.AccentInk, style = MaterialTheme.typography.labelLarge,
        modifier = modifier.heightIn(min = 48.dp).clickable { open(ctx, url) }.padding(vertical = 14.dp, horizontal = 4.dp))
}

/** Not-affiliated disclaimer; short = the one-line form for the exam list. */
@Composable
fun Disclaimer(short: Boolean = false, modifier: Modifier = Modifier, center: Boolean = false) {
    Text(stringResource(if (short) R.string.disclaimer_short else R.string.disclaimer_full), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall,
        textAlign = if (center) androidx.compose.ui.text.style.TextAlign.Center else null, modifier = modifier)
}
