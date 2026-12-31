package com.wizlabs.photofit.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.photofit.R
import com.wizlabs.photofit.Screen
import com.wizlabs.photofit.data.Exporter
import com.wizlabs.photofit.data.PartKind
import com.wizlabs.photofit.data.Preset
import com.wizlabs.photofit.data.Work
import com.wizlabs.photofit.engine.Compliance
import com.wizlabs.photofit.engine.Render
import com.wizlabs.photofit.engine.Slot
import com.wizlabs.photofit.engine.SnipBrain
import com.wizlabs.photofit.engine.SnipEvent
import com.wizlabs.photofit.engine.TargetEncoder
import com.wizlabs.photofit.engine.Units
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.PrimaryButton
import com.wizlabs.photofit.ui.components.SpecText
import com.wizlabs.photofit.ui.components.TopBar
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizCard
import com.wizlabs.photofit.findActivity
import com.wizlabs.photofit.ui.components.partLabel
import com.wizlabs.photofit.ui.components.snipLine
import com.wizlabs.photofit.ui.mascot.Snip
import com.wizlabs.photofit.ui.motion.enterRise
import com.wizlabs.photofit.ui.motion.rememberWizFeel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Which parts "Make both" runs, in order: the first photo, then the first signature. Null when the exam has no such pair. */
fun pairOrderOf(p: Preset): List<Int>? {
    val photo = p.parts.indexOfFirst { (it.kind == PartKind.PHOTO || it.kind == PartKind.POSTCARD) && !it.liveCapture }
    val sign = p.parts.indexOfFirst { it.kind == PartKind.SIGNATURE }
    return if (photo >= 0 && sign >= 0) listOf(photo, sign) else null
}

/** Step 2 of "Make both": the photo is done; pick the signature picture (or skip it). */
@Composable
fun PairNextScreen(presetId: String, onPicked: (Int) -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val p = Work.preset
    val idx = Work.pairOrder.getOrNull(Work.pairStep)
    if (p == null || idx == null) { com.wizlabs.photofit.ui.components.EmptyState(stringResource(R.string.nothing_here), onBack); return }
    val part = p.parts[idx]
    val ctx = LocalContext.current
    var camUri by rememberSaveable { mutableStateOf<String?>(null) }
    fun start(uri: Uri) { Work.partIndex = idx; Work.sourceUri = uri; Work.source = null; onPicked(idx) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) start(uri) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) camUri?.let { start(Uri.parse(it)) } }
    val done = Work.pairItems.firstOrNull()
    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(p.name, stringResource(R.string.step_of, Work.pairStep + 1, Work.pairOrder.size), onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            if (done != null) {
                WizCard(Modifier.fillMaxWidth().enterRise(0)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(done.rendered.asImageBitmap(), null, contentScale = ContentScale.Fit, filterQuality = FilterQuality.High,
                            modifier = Modifier.height(64.dp).aspectRatio(done.rendered.width.toFloat() / done.rendered.height).clip(RoundedCornerShape(8.dp)).border(1.dp, Wiz.Line, RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.part_done, partLabel(done.part)), color = Wiz.Good, style = MaterialTheme.typography.titleMedium)
                            Text("\u2066" + stringResource(R.string.kb_value, TargetEncoder.kb(done.output.bytes.size)) + "\u2069", color = Wiz.Muted, style = com.wizlabs.photofit.ui.components.MonoStyle)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            Text(stringResource(R.string.next_part, partLabel(part)), color = Wiz.Text, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(SpecText.line(part), color = Wiz.Muted, style = MaterialTheme.typography.bodyMedium)
            part.hint?.let { Spacer(Modifier.height(4.dp)); Text(it, color = Wiz.Muted, style = MaterialTheme.typography.bodySmall) }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(stringResource(R.string.pick_gallery), { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(R.string.take_photo), { val u = Exporter.cameraUri(ctx); camUri = u.toString(); camera.launch(u) }, Modifier.weight(1f))
                GhostButton(stringResource(R.string.skip_part), onSkip, Modifier.weight(1f))
            }
        }
    }
}

/** Both finished parts on one screen: two cards with their checks and KB gauges, Save both / Share both, then the ending. */
@Composable
fun ResultPairScreen(onFixSize: () -> Unit, onTellFriend: (String) -> Unit, onHome: () -> Unit, onBack: () -> Unit) {
    val p = Work.preset
    val items = Work.pairItems
    if (p == null || items.isEmpty()) { com.wizlabs.photofit.ui.components.EmptyState(stringResource(R.string.nothing_here), onBack); return }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val feel = rememberWizFeel()
    var tick by remember { mutableIntStateOf(0) }       // bumped when an item is re-encoded or saved
    var working by remember { mutableStateOf(false) }
    var savedAll by remember { mutableStateOf(items.all { it.savedUri != null }) }
    DisposableEffect(Unit) { onDispose { /* the pair is released when the Home screen takes over (App) */ } }

    val checks = remember(tick) { items.map { computeChecks(it.part, it.output, it.rendered, it.headRatio) } }
    val failed = checks.sumOf { Compliance.failed(it) }
    val allPass = failed == 0
    LaunchedEffect(Unit) { if (allPass) feel.play(Slot.FIT_SNAP) else feel.play(Slot.ERROR) }
    fun name(i: Work.PairItem) = Exporter.fileName(p.name, i.part, i.output.format)

    suspend fun finishSave() {
        savedAll = items.all { it.savedUri != null }
        if (savedAll) {
            tick++; feel.play(if (allPass) Slot.SUCCESS else Slot.POP)
            com.wizlabs.photofit.data.LastJob.clear(ctx)
            com.wizlabs.photofit.SaveMoment.report(ctx.findActivity())
        }
        if (!savedAll) Exporter.saveFailed(ctx)
        working = false
    }
    // Android 8-9: one folder pick, then both files are written into it.
    val tree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri == null) { working = false; return@rememberLauncherForActivityResult }
        scope.launch {
            withContext(Dispatchers.IO) { items.forEach { if (it.savedUri == null) it.savedUri = Exporter.saveToTree(ctx, uri, it.output.bytes, name(it), it.output.format) } }
            finishSave()
        }
    }
    fun saveBoth() {
        working = true; feel.tap()
        if (!Exporter.canAutoSave()) { tree.launch(null); return }
        scope.launch {
            withContext(Dispatchers.IO) { items.forEach { if (it.savedUri == null) it.savedUri = Exporter.save(ctx, it.output.bytes, name(it), it.output.format) } }
            finishSave()
        }
    }
    fun reencode(i: Work.PairItem, maxB: Int?, minB: Int?) {
        working = true
        scope.launch {
            val r = withContext(Dispatchers.Default) { Render.encode(i.rendered, i.part, maxB, minB) }
            i.output = r; i.savedUri = null; savedAll = false; tick++; working = false
        }
    }
    val event = when {
        !allPass -> SnipEvent.PairAlmost
        savedAll -> SnipEvent.PairSaved(p.name)
        else -> SnipEvent.AllChecksPass(items.first().output.widthPx, items.first().output.heightPx, items.first().output.bytes.size / 1000)
    }
    val mood = SnipBrain.react(event)
    val savedMood = SnipBrain.react(SnipEvent.Saved)

    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(p.name, stringResource(R.string.pair_title), onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            // Summary: the one thing noticed first is "Both fit"; Snip sits small at the top right, never over a photo.
            WizCard(Modifier.fillMaxWidth().enterRise(0)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(if (allPass) (if (items.size > 1) R.string.both_fit else R.string.all_checks_pass) else R.string.needs_a_fix),
                            color = if (allPass) Wiz.Good else Wiz.Bad, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(2.dp))
                        Text(snipLine(event), color = Wiz.Muted, style = MaterialTheme.typography.bodyMedium)
                        if (savedAll) {
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(R.string.saved_to, (if (Exporter.canAutoSave()) "Pictures/" else "") + Exporter.FOLDER), color = Wiz.Good, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Snip(mood.expression, mood.action, 56.dp, oneShot = savedMood.shot, shotMs = savedMood.shotMs, shotKey = if (savedAll) 1 else 0)
                }
            }
            Spacer(Modifier.height(12.dp))
            items.forEachIndexed { n, it ->
                PartCard(it, checks[n], working, onSmaller = {
                    reencode(it, (it.output.bytes.size * 0.85).toInt().let { m -> it.part.kbMin?.let { k -> maxOf(k * 1024 + 512, m) } ?: m }, null)
                }, onBigger = {
                    reencode(it, it.part.kbMax?.let { k -> k * 1000 }, (it.output.bytes.size * 1.15).toInt().let { m -> it.part.kbMax?.let { k -> minOf(m, k * 1000 - 256) } ?: m })
                }, modifier = Modifier.enterRise(1 + n))
                Spacer(Modifier.height(12.dp))
            }
            if (!allPass) {
                Text(stringResource(R.string.fix_size_link), color = Wiz.AccentInk, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 48.dp).clickable(onClick = onFixSize).padding(vertical = 14.dp, horizontal = 4.dp))
            }
            Work.preset?.officialUrl?.let { com.wizlabs.photofit.ui.components.CheckOfficialLink(it) }
            if (savedAll && allPass && !working && com.wizlabs.photofit.ui.family.PdfMasterPromo.fits(p)) {
                com.wizlabs.photofit.ui.family.PdfMasterCard("pair_card", Modifier.padding(top = 24.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!savedAll) PrimaryButton(stringResource(if (items.size > 1) R.string.save_both else R.string.save), { saveBoth() }, Modifier.fillMaxWidth(), icon = Icons.Default.Check, enabled = !working)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(if (items.size > 1) R.string.share_both else R.string.share), {
                    feel.tap()
                    ctx.startActivity(Exporter.shareManyIntent(ctx, items.map { Triple(it.output.bytes, name(it), it.output.format) }))
                }, Modifier.weight(1f), icon = Icons.Default.Share)
                if (savedAll) GhostButton(stringResource(R.string.tell_friend), { onTellFriend(p.name) }, Modifier.weight(1f))
            }
            if (savedAll) GhostButton(stringResource(R.string.make_another), onHome, Modifier.fillMaxWidth())
            com.wizlabs.photofit.AdsSetup.NativeSlot(com.wizlabs.photofit.AdsSetup.RESULT_PAIR, visible = savedAll && !working)
        }
    }
}

/** One finished part: thumbnail, KB, the Fits / Check badge, the gauge and its checks. */
@Composable
private fun PartCard(item: Work.PairItem, checks: List<com.wizlabs.photofit.engine.Check>, working: Boolean, onSmaller: () -> Unit, onBigger: () -> Unit, modifier: Modifier = Modifier) {
    val o = item.output
    val ok = Compliance.failed(checks) == 0
    WizCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val img = remember(item.rendered) { item.rendered.asImageBitmap() }
                Image(img, null, contentScale = ContentScale.Fit, filterQuality = FilterQuality.High,
                    modifier = Modifier.height(84.dp).aspectRatio(item.rendered.width.toFloat() / item.rendered.height).clip(RoundedCornerShape(8.dp)).border(1.dp, Wiz.Line, RoundedCornerShape(8.dp)))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(partLabel(item.part), color = Wiz.Text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Badge(stringResource(if (ok) R.string.badge_fits else R.string.badge_check), if (ok) Wiz.Good else Wiz.Bad)
                    }
                    Text("\u2066" + stringResource(R.string.kb_value, TargetEncoder.kb(o.bytes.size)) + "\u2069", color = if (ok) Wiz.Text else Wiz.Bad, style = MaterialTheme.typography.displayLarge.copy(fontSize = 26.sp, lineHeight = 30.sp))
                    Text(stringResource(R.string.needed, SpecText.kb(item.part)), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
                    Text("${o.widthPx} × ${o.heightPx} px · ${o.format.ext.uppercase()}", color = Wiz.Muted, style = com.wizlabs.photofit.ui.components.MonoStyle.copy(fontSize = 12.sp, lineHeight = 16.sp))
                }
            }
            Box(Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) { KbGauge(o.bytes.size, item.part.kbMin, item.part.kbMax, o.ok, Modifier.size(width = 120.dp, height = 64.dp)) }
            CheckRows(checks)
            if (!ok) Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(R.string.smaller), { if (!working) onSmaller() }, Modifier.weight(1f))
                GhostButton(stringResource(R.string.bigger), { if (!working) onBigger() }, Modifier.weight(1f))
            }
        }
    }
}

/** "Fits" / "Check": icon-free pill, colour plus word so it never relies on colour alone. */
@Composable
private fun Badge(text: String, color: androidx.compose.ui.graphics.Color) {
    Text(text, color = color, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp))
}
