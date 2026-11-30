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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private enum class HomeSection {
    HOME, WRITING, ENGLISH, SCHOLARSHIPS, EARNING, GMAIL
}

@Composable
fun AppHomeScreen() {
    var splashVisible by remember { mutableStateOf(true) }
    var section by remember { mutableStateOf(HomeSection.HOME) }

    LaunchedEffect(Unit) {
        delay(1800)
        splashVisible = false
    }

    if (splashVisible) {
        SplashScreen()
    } else {
        when (section) {
            HomeSection.GMAIL -> Column {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                    TextButton(onClick = { section = HomeSection.HOME }) { Text("← Home") }
                }
                AutomationScreen()
            }
            else -> HomeDashboard(
                section = section,
                onSectionChange = { section = it }
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Welcome", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Text(
                "PROGAGENT.AI",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("The Unified AI Agent", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text("One Agent. All Tools. One Intelligence.")
            Spacer(Modifier.height(36.dp))
            HorizontalDivider()
            Spacer(Modifier.height(18.dp))
            Text("Powered by Progressive", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(20.dp))
            Text("Created by")
            Text("Mohammad Minhajul Hasan Ashim", fontWeight = FontWeight.SemiBold)
            Text("Executive Director")
            Text("Progressive Coaching & Training Center")
        }
    }
}

@Composable
private fun HomeDashboard(
    section: HomeSection,
    onSectionChange: (HomeSection) -> Unit
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PROGAGENT.AI", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("The Unified AI Agent", style = MaterialTheme.typography.headlineMedium)
        Text("Simple in Conversation. Powerful in Action. Honest in Every Answer.")

        if (section == HomeSection.HOME) {
            Text("Your workspace", style = MaterialTheme.typography.titleLarge)
            DashboardTile("Writing & Content", "Write, edit and organize drafts.", HomeSection.WRITING, onSectionChange)
            DashboardTile("English Courses", "British Council learning and English practice.", HomeSection.ENGLISH, onSectionChange)
            DashboardTile("Scholarships & Study Abroad", "International opportunities and official application sources.", HomeSection.SCHOLARSHIPS, onSectionChange)
            DashboardTile("Earning & Microjobs", "Admin, Student and Parent earning workspace.", HomeSection.EARNING, onSectionChange)
            DashboardTile("Gmail Automation", "Open the existing Progressive Gmail workflow.", HomeSection.GMAIL, onSectionChange)
            HorizontalDivider()
            Text("AI Characters", style = MaterialTheme.typography.titleLarge)
            Text("PROGAGENT.AI Personal Agent — Admin only")
            Text("Progarash.Tech — Progressive Student Mode")
            Text("Protech.Edu. — General Education Mode")
            Text("Connected models and services appear only after setup and verification.")
        } else {
            TextButton(onClick = { onSectionChange(HomeSection.HOME) }) { Text("← Home") }
            when (section) {
                HomeSection.WRITING -> {
                    Text("Writing & Content", style = MaterialTheme.typography.headlineSmall)
                    Text("Create a draft, note, application statement or message.")
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 8,
                        label = { Text("Your writing") }
                    )
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Progagent draft", draft))
                        },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Copy Draft") }
                    Text("Drafts are kept on this screen only; cloud saving is not connected yet.", style = MaterialTheme.typography.bodySmall)
                }
                HomeSection.ENGLISH -> {
                    Text("English Courses", style = MaterialTheme.typography.headlineSmall)
                    Text("Official British Council free learning resources. Course fees and certificate costs may differ; check each course page.")
                    OfficialLink("LearnEnglish", "https://learnenglish.britishcouncil.org/")
                    OfficialLink("British Council — Learn English Online", "https://www.britishcouncil.org/english/learn-online")
                    Text("Free learning content does not automatically mean a free certificate or paid course.", style = MaterialTheme.typography.bodySmall)
                }
                HomeSection.SCHOLARSHIPS -> {
                    Text("Study Abroad & Global Opportunities", style = MaterialTheme.typography.headlineSmall)
                    Text("Open each official programme site to verify current eligibility, deadlines and funding. No scholarship or visa is guaranteed.")
                    OfficialLink("Chevening", "https://www.chevening.org/")
                    OfficialLink("Commonwealth Scholarships", "https://cscuk.fcdo.gov.uk/")
                    OfficialLink("Erasmus Mundus", "https://erasmus-plus.ec.europa.eu/")
                    OfficialLink("DAAD Scholarships", "https://www.daad.de/en/")
                    OfficialLink("MEXT — Study in Japan", "https://www.studyinjapan.go.jp/en/")
                    OfficialLink("Türkiye Scholarships", "https://www.turkiyeburslari.gov.tr/")
                    OfficialLink("GKS — Study in Korea", "https://www.studyinkorea.go.kr/")
                    OfficialLink("Stipendium Hungaricum", "https://stipendiumhungaricum.hu/")
                    Text("Current-cycle deadlines and Bangladesh eligibility need live verification before applying.", style = MaterialTheme.typography.bodySmall)
                }
                HomeSection.EARNING -> {
                    Text("Earning & Microjobs", style = MaterialTheme.typography.headlineSmall)
                    Text("Separate workspaces are planned for Admin, Students and Parents.")
                    Text("Task categories: typing and data entry, translation, graphic design, website/app testing, content writing and research.")
                    Text("A task will appear only after Admin review. Reward, eligibility, deadline, review rules and payout terms must be shown before acceptance.")
                    Text("No guaranteed income. Payouts, wallets and task submission are not connected in this first UI step.", style = MaterialTheme.typography.bodySmall)
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun DashboardTile(
    title: String,
    description: String,
    target: HomeSection,
    onSectionChange: (HomeSection) -> Unit
) {
    OutlinedCard(
        onClick = { onSectionChange(target) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun OfficialLink(title: String, url: String) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text(title) }
}
