package com.wizlabs.photofit.ui.mascot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.engine.SnipAction
import com.wizlabs.photofit.engine.SnipExpression
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.motion.WizSettings
import com.wizlabs.photofit.ui.motion.rememberWizFeel
import com.wizlabs.photofit.ui.motion.rememberMotionAllowed
import kotlinx.coroutines.delay

/** Idle budget (1.5.0): Snip's loop runs at 10 fps and settles on a still frame 20 s after the last touch or event (was 15 fps, never settled). */
private const val SNIP_FPS = 10
private const val SNIP_SETTLE_NS = 20_000_000_000L

/** Snip's clock: ~[fps] frames a second while [running] (visible, focused, no Battery Saver, animations on); settles after [SNIP_SETTLE_NS], restarts on a touch or a new [wake] key. */
@Composable
private fun rememberAliveClock(running: Boolean, fps: Int, wake: Int): State<Float> {
    val t = remember { mutableFloatStateOf(0f) }
    val touches = com.wizlabs.photofit.ui.motion.MotionIdle.touches
    LaunchedEffect(running, fps, touches, wake) {
        if (!running) return@LaunchedEffect
        val pause = (1000L / fps - 8L).coerceAtLeast(8L)
        val start = System.nanoTime()
        var last = -1L
        while (System.nanoTime() - start < SNIP_SETTLE_NS) {
            withFrameNanos { now ->
                if (last >= 0) t.floatValue += ((now - last) / 1e9f).coerceAtMost(0.1f)
                last = now
            }
            delay(pause)
        }
    }
    return t
}

/**
 * Snip, code-drawn and always alive while visible (idle loop at 10 fps, settles after 20 s: blink, breathe, glances, an idle beat every 8-15 s).
 * Decorative: no content description; any line it says is real Text next to it. The clock is read only inside the draw
 * lambda. Reduce-motion, Battery Saver or an unfocused window freeze it on a still frame of [expression].
 * [oneShot] plays for ≤600 ms whenever [shotKey] changes, then Snip settles into [expression]. A tap plays one of four
 * delight reactions with a voice sound and a haptic tick (WizFeel).
 */
@Composable
fun Snip(
    expression: SnipExpression,
    action: SnipAction = SnipAction.NONE,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier,
    oneShot: SnipExpression? = null,
    shotMs: Int = 450,
    shotKey: Int = 0,
    lookAtSearch: Boolean = false,
    tappable: Boolean = true,
) {
    // "Show mascot" OFF removes Snip everywhere: nothing is drawn, no clock runs (the composable emits nothing).
    if (!WizSettings.showMascot) return
    val art = remember { SnipArt() }
    val pose = remember { SnipPose() }
    val driver = remember { SnipDriver() }
    val feel = rememberWizFeel()
    val allowed = rememberMotionAllowed()
    val clock = rememberAliveClock(running = allowed, fps = SNIP_FPS, wake = shotKey * 31 + expression.ordinal)
    LaunchedEffect(shotKey) { if (shotKey != 0) { driver.requestShot(oneShot, shotMs); oneShot?.let { feel.emotion(it) } } }
    var m = modifier.size(size).semantics { contentDescription = "" }
    if (tappable) m = m.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { driver.tap(); feel.mascotTap() }
    Canvas(m) {
        if (allowed) driver.frame(pose, clock.value, expression, action, lookAtSearch) else driver.still(pose, expression)
        art.draw(this, pose, Wiz.dark)
    }
}
