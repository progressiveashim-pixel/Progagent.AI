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

private enum class LearningMode { STUDENT, GENERAL }

@Composable
fun LearningDashboard(name: String, email: String, role: String) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(if (role == "STUDENT") LearningMode.STUDENT else LearningMode.GENERAL) }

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
                onClick = { if (role == "STUDENT") mode = LearningMode.STUDENT },
                label = { Text("Progarash.Tech") },
                enabled = role == "STUDENT"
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
                "Your Progressive learning space: learn, explore opportunities and build useful skills."
            else
                "Explore trusted learning resources and global education opportunities.",
            style = MaterialTheme.typography.bodyMedium
        )
        FeatureCard(
            title = "English Course",
            description = "Free British Council English practice for teens: reading, writing, listening, grammar, vocabulary and exam support.",
            action = "Open LearnEnglish Teens",
            onClick = { open("https://learnenglishteens.britishcouncil.org/") }
        )
        FeatureCard(
            title = "Scholarship",
            description = "Lu Memorial Scholarship: the 2027 high-school application is open to enrolled secondary/high-school students worldwide. No application fee; deadline 1 April 2027. Check eligibility before applying.",
            action = "View official application",
            onClick = { open("https://scholar.lu-memorial.org/apply/high-school/") }
        )
        FeatureCard(
            title = "Earning & Skills",
            description = "Build skills through supervised student projects, digital portfolios and school-approved opportunities. Any paid opportunity must be age-appropriate, verified and approved by a parent or guardian. Never pay a fee to unlock a promised job or income.",
            action = "Explore student projects",
            onClick = { open("https://scratch.mit.edu/") }
        )
        HorizontalDivider()
        Text("Study Abroad & Global Opportunities", style = MaterialTheme.typography.titleLarge)
        Text(
            "A separate space for country guides, university pathways, verified scholarships, application timelines and official requirements.",
            style = MaterialTheme.typography.bodyMedium
        )
        FeatureCard(
            title = "Study in the USA",
            description = "Official EducationUSA guidance on planning, applications, funding and study options.",
            action = "Visit EducationUSA",
            onClick = { open("https://educationusa.state.gov/") }
        )
        FeatureCard(
            title = "Study in the UK",
            description = "Official British Council guidance for international students exploring UK study.",
            action = "Visit Study UK",
            onClick = { open("https://study-uk.britishcouncil.org/") }
        )
        HorizontalDivider()
        Text("Account & Privacy", style = MaterialTheme.typography.titleMedium)
        Text(
            "Role: $role. Keep your Google account secure. Scholarship and study-abroad eligibility, deadlines and age requirements must be checked on the official provider website.",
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
