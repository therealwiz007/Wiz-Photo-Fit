package com.wizlabs.photofit.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.wizlabs.photofit.R
import com.wizlabs.photofit.findActivity
import com.wizlabs.photofit.ui.components.EmptyState
import com.wizlabs.photofit.data.Exporter
import com.wizlabs.photofit.engine.SnipEvent
import com.wizlabs.photofit.engine.Slot
import com.wizlabs.photofit.ui.components.S
import com.wizlabs.photofit.ui.components.partLabel
import com.wizlabs.photofit.ui.components.texts
import com.wizlabs.photofit.data.Work
import com.wizlabs.photofit.engine.Render
import com.wizlabs.photofit.engine.TargetEncoder
import com.wizlabs.photofit.engine.Units
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.PrimaryButton
import com.wizlabs.photofit.ui.components.SpecText
import com.wizlabs.photofit.ui.components.TopBar
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.components.WizCard
import com.wizlabs.photofit.ui.motion.enterRise
import com.wizlabs.photofit.ui.motion.rememberWizFeel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ResultScreen(onNextPart: (() -> Unit)?, onPrint: (() -> Unit)? = null, onFixSize: () -> Unit = {}, onTellFriend: () -> Unit = {}, onHome: () -> Unit = {}, onBack: () -> Unit) {
    val part = Work.part; var out by remember { mutableStateOf(Work.output) }
    val img = Work.rendered
    if (part == null || out == null || img == null) { EmptyState(stringResource(R.string.nothing_here), onBack); return }
    val o = out!!
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val feel = rememberWizFeel()
    val name = remember(o) { Exporter.fileName(Work.preset?.name ?: "photo", part, o.format) }
    var saved by remember { mutableStateOf(Work.savedUri != null) }
    var working by remember { mutableStateOf(false) }
    var shareN by remember { mutableStateOf(0) }
    val createDoc = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(o.format.mime)) { uri ->
        if (uri != null) { if (Exporter.writeTo(ctx, uri, o.bytes)) { Work.savedUri = uri; saved = true; feel.confirm() } else Exporter.saveFailed(ctx) }
    }
    // Auto-save on Android 10+ (no permission needed)
    LaunchedEffect(o) {
        if (o.ok && Exporter.canAutoSave() && Work.savedUri == null) {
            val u = withContext(Dispatchers.IO) { Exporter.save(ctx, o.bytes, name, o.format) }
            if (u != null) { Work.savedUri = u; saved = true }
        }
    }
    val checks = remember(o, part) { computeChecks(part, o, img) }
    val allPass = com.wizlabs.photofit.engine.Compliance.failed(checks) == 0
    // A check passes: the tape snaps (or the soft "error" fall); once per file.
    LaunchedEffect(o) { if (allPass) feel.play(Slot.FIT_SNAP) else feel.play(Slot.ERROR) }
    // Peak + rating moment: a Save completed (auto-save on Android 10+, or the Save button).
    LaunchedEffect(saved) {
        if (saved) {
            com.wizlabs.photofit.data.LastJob.clear(ctx)
            com.wizlabs.photofit.SaveMoment.report(ctx.findActivity())
        }
    }
    fun reencode(maxB: Int?, minB: Int?) {
        working = true
        scope.launch {
            val r = withContext(Dispatchers.Default) { Render.encode(img, part, maxB, minB) }
            Work.output = r; Work.savedUri = null; saved = false; out = r; working = false
        }
    }
    val preview = remember(img) { img.asImageBitmap() }

    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(stringResource(if (o.ok) R.string.ready else R.string.almost), Work.preset?.name, onBack = onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(6.dp))
            // show the small file big enough to judge (pixels are scaled up for display only)
            Image(preview, null, contentScale = ContentScale.Fit, filterQuality = androidx.compose.ui.graphics.FilterQuality.High,
                modifier = Modifier.fillMaxWidth(if (img.width < img.height) 0.36f else 0.7f)
                    .aspectRatio(img.width.toFloat() / img.height).enterRise(0).clip(RoundedCornerShape(10.dp)).border(1.dp, Wiz.Line, RoundedCornerShape(10.dp)))
            Spacer(Modifier.height(16.dp))
            WizCard(Modifier.fillMaxWidth().enterRise(1)) {
                Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    KbGauge(o.bytes.size, part.kbMin, part.kbMax, o.ok)
                    Text("\u2066${TargetEncoder.kb(o.bytes.size)} KB\u2069", color = if (o.ok) Wiz.Text else Wiz.Bad, style = MaterialTheme.typography.displayLarge)
                    Text(stringResource(R.string.needed, SpecText.kb(part)), color = Wiz.Muted, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Text("${o.widthPx} × ${o.heightPx} px  ·  ${Units.fmt(Units.pxToCm(o.widthPx, o.dpi))} × ${Units.fmt(Units.pxToCm(o.heightPx, o.dpi))} cm @ ${o.dpi} dpi  ·  ${o.format.ext.uppercase()}",
                        color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
                    Work.notice?.let { Spacer(Modifier.height(6.dp)); Text(it, color = Wiz.Warn, style = MaterialTheme.typography.bodySmall) }
                    if (o.padded) Text(stringResource(R.string.padded_note), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
                    if (saved) Text(if (Exporter.canAutoSave()) stringResource(R.string.saved_to, (if (o.format.ext == "pdf") "Download" else "Pictures") + "/" + Exporter.FOLDER) else stringResource(R.string.saved),
                        color = Wiz.Good, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(12.dp))
            CheckCard(checks, o, shareN * 2 + (if (saved) 1 else 0), if (saved) Work.preset?.name else null, Modifier.enterRise(2))
            if (!allPass) {
                Text(stringResource(R.string.fix_size_link), color = Wiz.AccentInk, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heightIn(min = 48.dp).clickable(onClick = onFixSize).padding(vertical = 14.dp, horizontal = 4.dp))
            }
            Work.preset?.officialUrl?.let { com.wizlabs.photofit.ui.components.CheckOfficialLink(it) }
            val original = Work.source
            if (original != null) {
                Spacer(Modifier.height(12.dp))
                CompareCard(original, img)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(R.string.smaller), { reencode((o.bytes.size * 0.85).toInt().let { m -> part.kbMin?.let { maxOf(it * 1024 + 512, m) } ?: m }, null) }, Modifier.weight(1f), icon = Icons.Default.KeyboardArrowDown)
                GhostButton(stringResource(R.string.bigger), { reencode(part.kbMax?.let { it * 1000 }, (o.bytes.size * 1.15).toInt().let { m -> part.kbMax?.let { minOf(m, it * 1000 - 256) } ?: m }) }, Modifier.weight(1f), icon = Icons.Default.KeyboardArrowUp)
            }
            // Last in the list, so it never pushes a control while the user is tapping.
            if (saved && allPass && !working && onNextPart == null && com.wizlabs.photofit.ui.family.PdfMasterPromo.fits(Work.preset)) {
                com.wizlabs.photofit.ui.family.PdfMasterCard("result_card", Modifier.padding(top = 12.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(stringResource(R.string.share), { feel.tap(); shareN++; ctx.startActivity(Exporter.shareIntent(ctx, o.bytes, name, o.format)) }, Modifier.fillMaxWidth(), icon = Icons.Default.Share, enabled = !working)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!Exporter.canAutoSave() || !saved) GhostButton(stringResource(R.string.save), {
                    if (Exporter.canAutoSave()) scope.launch {
                        val u = withContext(Dispatchers.IO) { Exporter.save(ctx, o.bytes, name, o.format) }
                        if (u != null) { Work.savedUri = u; saved = true; feel.confirm() } else Exporter.saveFailed(ctx)
                    } else createDoc.launch(name)
                }, Modifier.weight(1f))
                if (onPrint != null) GhostButton(stringResource(R.string.print_sheet), onPrint, Modifier.weight(1f))
                if (onNextPart != null) GhostButton(stringResource(R.string.next_part, Work.preset?.parts?.getOrNull(Work.partIndex + 1)?.let { partLabel(it) } ?: ""), onNextPart, Modifier.weight(1f))
            }
            if (saved) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(R.string.make_another), onHome, Modifier.weight(1f))
                GhostButton(stringResource(R.string.tell_friend), onTellFriend, Modifier.weight(1f))
            }
            com.wizlabs.photofit.AdsSetup.NativeSlot(com.wizlabs.photofit.AdsSetup.RESULT, visible = saved && !working && onNextPart == null)
        }
    }
}

/** Half-dial: green band = allowed KB range, needle = this file. Needle springs into place on landing. */
@Composable
internal fun KbGauge(bytes: Int, kbMin: Int?, kbMax: Int?, ok: Boolean, modifier: Modifier = Modifier.size(width = 150.dp, height = 80.dp)) {
    val maxKb = (kbMax ?: (bytes / 1024 * 2).coerceAtLeast(20)).toFloat()
    val span = maxKb * 1.3f
    val v = (bytes / 1024f / span).coerceIn(0f, 1f)
    val a = remember { Animatable(0f) }
    LaunchedEffect(bytes) { a.animateTo(v, spring(dampingRatio = 0.6f, stiffness = 120f)) }
    Canvas(modifier) {
        val r = size.width * 0.42f; val c = Offset(size.width / 2, size.height * 0.95f)
        val tl = Offset(c.x - r, c.y - r); val sz = Size(r * 2, r * 2); val st = Stroke(12.dp.toPx(), cap = StrokeCap.Round)
        drawArc(Wiz.PanelHi, 180f, 180f, false, tl, sz, style = st)
        val lo = (kbMin ?: 0) / span; val hi = maxKb / span
        drawArc(Wiz.Good.copy(alpha = 0.8f), 180f + 180f * lo, 180f * (hi - lo), false, tl, sz, style = st)
        val ang = (180f + 180f * a.value) * (PI.toFloat() / 180f)
        drawLine(if (ok) Wiz.Text else Wiz.Bad, c, Offset(c.x + cos(ang) * r * 0.82f, c.y + sin(ang) * r * 0.82f), 4.dp.toPx(), StrokeCap.Round)
        drawCircle(Wiz.Accent, 7.dp.toPx(), c)
    }
}

/** Measured from the real output, never guessed (engine/Compliance.kt does the comparing). */
internal fun computeChecks(part: com.wizlabs.photofit.data.Part, o: Render.Output, img: android.graphics.Bitmap, headRatio: Float? = Work.headRatio): List<com.wizlabs.photofit.engine.Check> {
    val t = part.size.targetPx()
    val flexible = part.size.px == null && part.size.phys == null || part.size.pxMin != null
    val rule = when (part.background) { com.wizlabs.photofit.data.Bg.WHITE -> com.wizlabs.photofit.engine.BgRule.WHITE; com.wizlabs.photofit.data.Bg.LIGHT -> com.wizlabs.photofit.engine.BgRule.LIGHT; else -> null }
    val spec = com.wizlabs.photofit.engine.ComplianceSpec(
        if (flexible) o.widthPx else t.w, if (flexible) o.heightPx else t.h, part.kbMin, part.kbMax, part.format.ext,
        dpi = if (part.size.phys != null) part.size.dpi else null,
        background = if (part.kind == com.wizlabs.photofit.data.PartKind.PHOTO) rule else null,
        headRatio = if (headRatio != null) com.wizlabs.photofit.data.IdPresets.headRatio[Work.preset?.id] else null,
    )
    val corner = runCatching {
        val w = img.width; val h = img.height
        val px = intArrayOf(img.getPixel(1, 1), img.getPixel(w - 2, 1), img.getPixel(1, h - 2), img.getPixel(w - 2, h - 2))
        fun avg(sh: Int) = px.sumOf { it shr sh and 0xFF } / 4
        (avg(16) shl 16) or (avg(8) shl 8) or avg(0)
    }.getOrNull()
    return com.wizlabs.photofit.engine.Compliance.evaluate(spec, com.wizlabs.photofit.engine.Measured(o.widthPx, o.heightPx, o.bytes.size, o.format.ext, o.dpi, corner, headRatio))
}

@Composable
private fun CheckCard(checks: List<com.wizlabs.photofit.engine.Check>, o: Render.Output, savedKey: Int, savedExam: String?, modifier: Modifier = Modifier) {
    val failed = com.wizlabs.photofit.engine.Compliance.failed(checks)
    // Saved and everything passes: the peak moment ("Fits <exam>. You're ready to upload.").
    val event = when {
        failed > 0 -> SnipEvent.ChecksFail(failed)
        savedExam != null -> SnipEvent.PairSaved(savedExam)
        else -> SnipEvent.AllChecksPass(o.widthPx, o.heightPx, o.bytes.size / 1000)
    }
    val mood = com.wizlabs.photofit.engine.SnipBrain.react(event)
    WizCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val savedMood = com.wizlabs.photofit.engine.SnipBrain.react(SnipEvent.Saved)
                com.wizlabs.photofit.ui.mascot.Snip(mood.expression, mood.action, 56.dp, oneShot = savedMood.shot, shotMs = savedMood.shotMs, shotKey = savedKey)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(if (failed == 0) R.string.all_checks_pass else R.string.needs_a_fix), color = if (failed == 0) Wiz.Good else Wiz.Bad, style = MaterialTheme.typography.titleMedium)
                    Text(com.wizlabs.photofit.ui.components.snipLine(event), color = Wiz.Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            CheckRows(checks)
        }
    }
}

/** The measured checks, one row each (name, detail, and the fix when it fails). */
@Composable
internal fun CheckRows(checks: List<com.wizlabs.photofit.engine.Check>) {
    for (c in checks) {
        val (name, detail, fix) = c.texts()
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
            Icon(if (c.pass) Icons.Default.CheckCircle else Icons.Default.Warning, stringResource(if (c.pass) R.string.pass else R.string.fail), tint = if (c.pass) Wiz.Good else Wiz.Bad, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Wiz.Text, style = MaterialTheme.typography.labelLarge)
                Text(detail, color = Wiz.Muted, style = com.wizlabs.photofit.ui.components.MonoStyle.copy(fontSize = 12.sp, lineHeight = 16.sp))
                if (!c.pass && fix != null) Text(fix, color = Wiz.Bad, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Drag the divider, or use the two buttons (TalkBack-friendly alternative). */
@Composable
private fun CompareCard(original: android.graphics.Bitmap, final: android.graphics.Bitmap) {
    val before = remember(original) { original.asImageBitmap() }
    val after = remember(final) { final.asImageBitmap() }
    var split by remember { mutableStateOf(0.5f) }
    WizCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.before_after), color = Wiz.Text, style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(if (final.width < final.height) 0.55f else 1f).clip(RoundedCornerShape(10.dp))) {
                com.wizlabs.photofit.ui.components.CompareSlider(before, after, split, { split = it })
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(stringResource(R.string.original), { split = 1f })
                GhostButton(stringResource(R.string.final_label), { split = 0f })
            }
        }
    }
}
