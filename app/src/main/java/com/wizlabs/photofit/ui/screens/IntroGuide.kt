package com.wizlabs.photofit.ui.screens

import com.wizlabs.photofit.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.engine.SnipAction
import com.wizlabs.photofit.engine.SnipExpression
import com.wizlabs.photofit.ui.components.GhostButton
import com.wizlabs.photofit.ui.components.PrimaryButton
import com.wizlabs.photofit.ui.components.Wiz
import com.wizlabs.photofit.ui.mascot.Snip

private data class Card(@androidx.annotation.StringRes val title: Int, @androidx.annotation.StringRes val body: Int, val face: SnipExpression, val action: SnipAction)

private val cards = listOf(
    Card(R.string.intro_1_t, R.string.intro_1_b, SnipExpression.HAPPY, SnipAction.WAVE),
    Card(R.string.intro_2_t, R.string.intro_2_b, SnipExpression.NEUTRAL, SnipAction.NONE),
    Card(R.string.intro_3_t, R.string.intro_3_b, SnipExpression.PROUD, SnipAction.FLOURISH),
)

/** First-run guide: three skippable cards with Snip. Shown once; reachable again from About. */
@Composable
fun IntroGuide(onDone: () -> Unit) {
    var i by rememberSaveable { mutableIntStateOf(0) }
    val c = cards[i]
    Column(
        Modifier.fillMaxSize().background(Wiz.Bg).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { GhostButton(stringResource(R.string.skip), onDone) }
        Spacer(Modifier.weight(1f))
        Snip(c.face, c.action, 140.dp)
        Spacer(Modifier.height(24.dp))
        Text(stringResource(c.title), color = Wiz.Text, style = MaterialTheme.typography.displayLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(stringResource(c.body), color = Wiz.Muted, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        com.wizlabs.photofit.ui.components.Disclaimer(center = true, modifier = Modifier.padding(bottom = 14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(cards.size) { n -> Box(Modifier.size(8.dp).clip(CircleShape).background(if (n == i) Wiz.AccentInk else Wiz.Line)) }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(stringResource(if (i == cards.lastIndex) R.string.start else R.string.next), { if (i == cards.lastIndex) onDone() else i++ }, Modifier.fillMaxWidth())
    }
}
