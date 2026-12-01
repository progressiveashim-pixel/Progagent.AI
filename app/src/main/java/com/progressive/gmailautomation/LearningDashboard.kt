package com.progressive.gmailautomation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun LearningDashboard(name: String, email: String, role: String) {
    val context = LocalContext.current
    val isStudent = role == "STUDENT"
    var mode by remember { mutableStateOf(if (isStudent) LearningMode.STUDENT else LearningMode.GENERAL) }

    fun open(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PROGAGENT.AI", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Welcome, ${name.ifBlank { "Learner" }}", style = MaterialTheme.typography.headlineSmall)
        Text(email, style = MaterialTheme.typography.bodySmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == LearningMode.STUDENT,
                onClick = { if (isStudent) mode = LearningMode.STUDENT },
                label = { Text("Progarash.Tech") },
                enabled = isStudent
            )
            FilterChip(
                selected = mode == LearningMode.GENERAL,
                onClick = { mode = LearningMode.GENERAL },
                label = { Text("Protech.Edu.") }
            )
        }

        Text(
            if (mode == LearningMode.STUDENT) "Progressive Student Mode • PorgArash"
            else "General Education Mode • Open for everyone",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            if (mode == LearningMode.STUDENT)
                "A student-focused space for English practice, school-level scholarship information and safe project-based digital skills."
            else
                "A broader learning space for learners and families, with academic resources, technology pathways and scholarship routes for different study levels.",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            if (mode == LearningMode.STUDENT) "Student Learning & Opportunities"
            else "General Learning Resources",
            style = MaterialTheme.typography.titleLarge
        )
        LearningContentCatalog.resourcesFor(mode).forEach { resource ->
            FeatureCard(
                title = resource.title,
                description = resource.description,
                action = resource.action,
                onClick = { open(resource.url) }
            )
        }

        HorizontalDivider()
        Text("Study Abroad & Global Opportunities", style = MaterialTheme.typography.titleLarge)
        Text(
            "A separate section for country guides, university pathways, official funding information, application timelines and entry requirements.",
            style = MaterialTheme.typography.bodyMedium
        )
        LearningContentCatalog.studyAbroad.forEach { resource ->
            FeatureCard(
                title = resource.title,
                description = resource.description,
                action = resource.action,
                onClick = { open(resource.url) }
            )
        }

        HorizontalDivider()
        Text("Account & Privacy", style = MaterialTheme.typography.titleMedium)
        Text(
            "Role: $role. Keep your Google account secure. Check eligibility, age requirements and deadlines on each official provider website before applying.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun FeatureCard(title: String, description: String, action: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(description, style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onClick) { Text(action) }
        }
    }
}
