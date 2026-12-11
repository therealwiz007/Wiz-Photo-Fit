package com.wizlabs.photofit.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.wizlabs.photofit.R
import com.wizlabs.photofit.engine.SnipExpression
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.PrimaryButton
import com.wizlabs.photofit.ui.components.S
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.mascot.SnipArt
import com.wizlabs.photofit.ui.mascot.SnipPose
import com.wizlabs.photofit.ui.motion.rememberWizFeel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The brag card (S12): drawn in code, Snip proud on indigo, "<exam> photo + signature ready", "Made with Wiz Photo Fit".
 * It carries only this card, never the student's photo. Offered at the peak moment, never forced; no ads on it.
 */
object ShareCard {
    const val PACKAGE = "com.wizlabs.photofit"
    const val W = 1080
    const val H = 1350

    /** Play link with the install-referrer tag (read by Play Install Referrer; needs no permission). */
    fun playLink(pkg: String = PACKAGE, medium: String = "photofit"): String =
        "https://play.google.com/store/apps/details?id=$pkg&referrer=utm_source%3Dshare%26utm_medium%3D$medium"

    /** The text that travels with the card. */
    fun shareText(headline: String, link: String = playLink()): String = "$headline\n$link"

    /** Exam name shortened so the card line fits two lines of the card. */
    fun shortExam(exam: String, max: Int = 34): String = if (exam.length <= max) exam else exam.take(max - 1).trimEnd() + "\u2026"

    /** Draws the card. Call off the main thread. */
    fun render(headline: String, sub: String): Bitmap {
        val img = ImageBitmap(W, H)
        val bmp = img.asAndroidBitmap()
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, H.toFloat(), 0xFF4338CA.toInt(), 0xFF312E81.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W.toFloat(), H.toFloat(), p); p.shader = null
        // soft rings behind Snip
        p.style = Paint.Style.STROKE; p.strokeWidth = 4f; p.color = 0x22FFFFFF
        for (r in listOf(300f, 420f, 540f)) c.drawCircle(W / 2f, 520f, r, p)
        p.style = Paint.Style.FILL
        // Snip, proud
        val pose = SnipPose(); pose.snap(SnipExpression.PROUD)
        val art = SnipArt()
        val scope = CanvasDrawScope()
        scope.draw(Density(1f), LayoutDirection.Ltr, ComposeCanvas(c), Size(W.toFloat(), H.toFloat())) {
            val s = 560f
            translate((W - s) / 2f, 520f - s / 2f) {
                scale(s / 100f, s / 100f, androidx.compose.ui.geometry.Offset.Zero) { art.draw(this, pose, true) }
            }
        }
        // headline (wrapped to 2 lines), sub line, brand
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); p.textAlign = Paint.Align.CENTER
        p.textSize = 72f
        var y = 960f
        for (line in wrap(headline, p, W - 160f)) { c.drawText(line, W / 2f, y, p); y += 88f }
        p.typeface = Typeface.DEFAULT; p.textSize = 44f; p.color = 0xCCFFFFFF.toInt()
        c.drawText(sub, W / 2f, y + 24f, p)
        // check badge
        p.color = 0xFF34D399.toInt(); c.drawCircle(W / 2f, 160f, 54f, p)
        p.color = 0xFF0E1020.toInt(); p.style = Paint.Style.STROKE; p.strokeWidth = 12f; p.strokeCap = Paint.Cap.ROUND
        c.drawLine(W / 2f - 24f, 160f, W / 2f - 6f, 180f, p); c.drawLine(W / 2f - 6f, 180f, W / 2f + 28f, 138f, p)
        p.style = Paint.Style.FILL
        // pill with the app name at the bottom
        p.color = 0x26FFFFFF; c.drawRoundRect(RectF(160f, 1190f, W - 160f, 1280f), 45f, 45f, p)
        p.color = Color.WHITE; p.textSize = 42f; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        c.drawText("Wiz Photo Fit", W / 2f, 1250f, p)
        return bmp
    }

    private fun wrap(text: String, p: Paint, max: Float): List<String> {
        val out = ArrayList<String>(); var cur = ""
        for (w in text.split(' ')) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (p.measureText(t) <= max || cur.isEmpty()) cur = t else { out += cur; cur = w }
        }
        if (cur.isNotEmpty()) out += cur
        return out.take(3)
    }

    /** Sends the card + the Play link through the share sheet (FileProvider, no permission). */
    fun share(ctx: Context, card: Bitmap, text: String) {
        val dir = File(ctx.cacheDir, "share").apply { mkdirs() }
        val f = File(dir, "wiz_photo_fit_card.png")
        f.outputStream().use { card.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); putExtra(Intent.EXTRA_TEXT, text); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(send, ctx.getString(R.string.tell_friend)))
    }
}

/** Preview of the card with "Share" and "Not now". No ads, nothing forced. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardSheet(exam: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val feel = rememberWizFeel()
    val headline = stringResource(R.string.card_headline, ShareCard.shortExam(exam))
    val sub = stringResource(R.string.card_sub)
    val card by produceState<Bitmap?>(null, headline) { value = withContext(Dispatchers.Default) { ShareCard.render(headline, sub) } }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Wiz.Panel, contentColor = Wiz.Text) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.tell_friend), color = Wiz.Text, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.card_note), color = Wiz.Muted, style = MaterialTheme.typography.bodyMedium)
            card?.let {
                val img = remember(it) { it.asImageBitmap() }
                Image(img, stringResource(R.string.card_headline, ShareCard.shortExam(exam)), Modifier.fillMaxWidth(0.62f).aspectRatio(ShareCard.W.toFloat() / ShareCard.H).clip(RoundedCornerShape(16.dp)).align(androidx.compose.ui.Alignment.CenterHorizontally))
            } ?: Spacer(Modifier.height(240.dp))
            PrimaryButton(stringResource(R.string.share), { feel.tap(); card?.let { ShareCard.share(ctx, it, ShareCard.shareText(headline)) }; onDismiss() }, Modifier.fillMaxWidth(), enabled = card != null)
            GhostButton(stringResource(R.string.not_now), onDismiss, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
        }
    }
}
