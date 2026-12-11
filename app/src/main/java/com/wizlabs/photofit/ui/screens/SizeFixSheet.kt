package com.wizlabs.photofit.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.R
import com.wizlabs.photofit.Screen
import com.wizlabs.photofit.data.ImgFormat
import com.wizlabs.photofit.data.LenUnit
import com.wizlabs.photofit.data.PartKind
import com.wizlabs.photofit.data.PresetRepo
import com.wizlabs.photofit.data.SizeFix
import com.wizlabs.photofit.data.Work
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.PrimaryButton
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.motion.rememberWizFeel

/**
 * "Fix a size error" (no ads, no mascot: it is an input form). The student types what the portal asked for; chips cover the
 * common values. It builds a temporary custom preset (saved only with "Save as preset"), then photo picker -> Editor -> Result.
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SizeFixSheet(repo: PresetRepo, open: (Screen) -> Unit, onDismiss: () -> Unit, onCompress: () -> Unit) {
    val ctx = LocalContext.current
    val feel = rememberWizFeel()
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var kind by rememberSaveable { mutableStateOf(PartKind.PHOTO) }
    var kbMin by rememberSaveable { mutableStateOf("") }
    var kbMax by rememberSaveable { mutableStateOf("") }
    var w by rememberSaveable { mutableStateOf("") }
    var h by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf(LenUnit.PX) }
    var dpi by rememberSaveable { mutableStateOf("200") }
    var fmt by rememberSaveable { mutableStateOf(ImgFormat.JPG) }
    var savePreset by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<SizeFix.Error?>(null) }
    LaunchedEffect(Unit) { feel.play(com.wizlabs.photofit.engine.Slot.POP) }

    fun input() = SizeFix.Input(kind, kbMin.toIntOrNull(), kbMax.toIntOrNull(), w.replace(',', '.').toFloatOrNull(), h.replace(',', '.').toFloatOrNull(), unit, dpi.toIntOrNull() ?: 0, fmt)
    fun name(i: SizeFix.Input): String = ctx.getString(R.string.portal_size_name, com.wizlabs.photofit.engine.Units.fmt(i.width ?: 0f) + "×" + com.wizlabs.photofit.engine.Units.fmt(i.height ?: 0f))

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val i = input()
        val built = SizeFix.build(i, name(i))
        if (built is SizeFix.Result.Ok) {
            var preset = built.preset
            if (savePreset) { preset = preset.copy(id = PresetRepo.newId()); repo.saveMine(preset) }
            Work.endPair(); Work.clearImages(); Work.preset = preset; Work.partIndex = 0; Work.sourceUri = uri
            onDismiss()
            open(Screen.Editor(preset.id, 0))
        }
    }
    fun go() {
        val e = SizeFix.validate(input())
        error = e
        if (e != null) { feel.reject(); return }
        feel.tap()
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Wiz.Panel, contentColor = Wiz.Text) {
        Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.fix_size_title), color = Wiz.Text, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.fix_size_hint), color = Wiz.Muted, style = MaterialTheme.typography.bodyMedium)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(stringResource(R.string.kind_photo), kind == PartKind.PHOTO) { kind = PartKind.PHOTO }
                Chip(stringResource(R.string.kind_signature), kind == PartKind.SIGNATURE) { kind = PartKind.SIGNATURE }
            }

            Text(stringResource(R.string.file_size_kb), color = Wiz.Text, style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((lo, hi) in SizeFix.kbChips) Chip(stringResource(R.string.kb_range, lo, hi), kbMin == "$lo" && kbMax == "$hi") { kbMin = "$lo"; kbMax = "$hi" }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(stringResource(R.string.min_kb), kbMin, Modifier.weight(1f), KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)) { kbMin = it.filter(Char::isDigit).take(5) }
                Field(stringResource(R.string.max_kb), kbMax, Modifier.weight(1f), KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)) { kbMax = it.filter(Char::isDigit).take(5) }
            }

            Text(stringResource(R.string.dimensions), color = Wiz.Text, style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((cw, ch) in SizeFix.sizeChips) Chip("$cw × $ch", unit == LenUnit.PX && w == "$cw" && h == "$ch") { unit = LenUnit.PX; w = "$cw"; h = "$ch" }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Field(stringResource(R.string.width), w, Modifier.weight(1f), KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)) { w = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(7) }
                Field(stringResource(R.string.height), h, Modifier.weight(1f), KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)) { h = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(7) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (u in listOf(LenUnit.PX, LenUnit.CM, LenUnit.MM)) Chip(u.label, unit == u) { unit = u }
                Chip("JPG", fmt == ImgFormat.JPG) { fmt = ImgFormat.JPG }
                Chip("PNG", fmt == ImgFormat.PNG) { fmt = ImgFormat.PNG }
            }
            if (unit != LenUnit.PX) Field(stringResource(R.string.dpi), dpi, Modifier.fillMaxWidth(), KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)) { dpi = it.filter(Char::isDigit).take(4) }

            error?.let {
                Text(stringResource(when (it) {
                    SizeFix.Error.NEED_SIZE -> R.string.err_need_size; SizeFix.Error.SIZE_RANGE -> R.string.err_size_range
                    SizeFix.Error.KB_ORDER -> R.string.err_kb_order; SizeFix.Error.KB_RANGE -> R.string.err_kb_range; SizeFix.Error.DPI -> R.string.err_dpi
                }), color = Wiz.Bad, style = MaterialTheme.typography.bodyMedium)
            }
            Chip(stringResource(R.string.save_as_preset), savePreset) { savePreset = !savePreset }
            PrimaryButton(stringResource(R.string.make_it_fit), { go() }, Modifier.fillMaxWidth(), icon = Icons.Default.Check)
            GhostButton(stringResource(R.string.only_kb), { onDismiss(); onCompress() }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
        }
    }
}
