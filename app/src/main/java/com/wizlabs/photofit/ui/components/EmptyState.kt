package com.wizlabs.photofit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wizlabs.photofit.R
import com.wizlabs.photofit.engine.SnipAction
import com.wizlabs.photofit.engine.SnipExpression
import com.wizlabs.photofit.ui.mascot.Snip

/** A calm "nothing here" state with a way back (replaces the old placeholder screen: no dead ends). */
@Composable
fun EmptyState(message: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Wiz.Bg).navigationBarsPadding()) {
        TopBar(stringResource(R.string.app_full_name), onBack = onBack)
        Column(Modifier.weight(1f).fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Snip(SnipExpression.SLEEPY, SnipAction.NONE, 64.dp)
            Spacer(Modifier.height(12.dp))
            Text(message, color = Wiz.Muted, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        PrimaryButton(stringResource(R.string.go_back), onBack, Modifier.fillMaxWidth().padding(16.dp))
    }
}
