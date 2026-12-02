package com.progressive.gmailautomation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun ProgressiveSplash(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1600)
        onFinished()
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.secondaryContainer
                )
            )
        ).padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Welcome", style = MaterialTheme.typography.titleMedium)
            Text("PROGAGENT.AI", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Text("The Unified AI Agent", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("One Agent. All Tools. One Intelligence.", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Text("Powered by Progressive", style = MaterialTheme.typography.titleMedium)
            Text(
                "Created by Mohammad Minhajul Hasan Ashim, Executive Director, Progressive Coaching & Training Center.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
