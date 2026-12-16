package com.progressive.gmailautomation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private data class AgentChatLine(val role: String, val content: String)

@Composable
fun AdminAgentChatScreen(sessionToken: String) {
    val scope = rememberCoroutineScope()
    val client = remember { OkHttpClient.Builder().callTimeout(40, TimeUnit.SECONDS).build() }
    var provider by remember { mutableStateOf("gemini") }
    var prompt by remember { mutableStateOf("") }
    var conversationId by remember { mutableStateOf<String?>(null) }
    val lines = remember { mutableStateListOf<AgentChatLine>() }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Admin-only AI chat. Provider keys stay on the secure backend.") }

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ProgAgent.AI Personal Agent", style = MaterialTheme.typography.titleLarge)
        Text("Admin only • Gemini / Claude", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = provider == "gemini", onClick = { provider = "gemini" }, label = { Text("Gemini") })
            FilterChip(selected = provider == "claude", onClick = { provider = "claude" }, label = { Text("Claude") })
        }
        Column(Modifier.fillMaxWidth().heightIn(min = 90.dp, max = 260.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lines.isEmpty()) Text("Ask a question to start your Admin conversation.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            lines.forEach { line ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (line.role == "user") "You" else "ProgAgent.AI", style = MaterialTheme.typography.labelMedium)
                        Text(line.content)
                    }
                }
            }
        }
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Message ProgAgent.AI") }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 5, enabled = !busy)
        Button(onClick = {
            val question = prompt.trim()
            if (question.isNotEmpty() && !busy) {
                prompt = ""
                lines.add(AgentChatLine("user", question))
                busy = true
                status = "Waiting for $provider…"
                scope.launch {
                    try {
                        val history = JSONArray()
                        lines.takeLast(20).forEach { line -> history.put(JSONObject().put("role", line.role).put("content", line.content)) }
                        val payload = JSONObject().put("provider", provider).put("messages", history)
                        conversationId?.let { payload.put("conversationId", it) }
                        val responseText = withContext(Dispatchers.IO) {
                            val body = payload.toString().toRequestBody("application/json".toMediaType())
                            val request = Request.Builder()
                                .url(BuildConfig.AUTH_API_BASE_URL.trimEnd('/') + "/admin/agent/chat")
                                .header("Authorization", "Bearer $sessionToken")
                                .post(body)
                                .build()
                            client.newCall(request).execute().use { response ->
                                val text = response.body?.string().orEmpty()
                                if (!response.isSuccessful) {
                                    val error = runCatching { JSONObject(text).optString("error") }.getOrNull()
                                    throw IllegalStateException(error?.takeIf { it.isNotBlank() } ?: "AI request failed (${response.code}).")
                                }
                                text
                            }
                        }
                        val data = JSONObject(responseText)
                        conversationId = data.optString("conversationId").takeIf { it.isNotBlank() }
                        lines.add(AgentChatLine("assistant", data.getString("answer")))
                        status = "Reply received from $provider."
                    } catch (error: Exception) {
                        lines.add(AgentChatLine("assistant", "Unable to respond: " + (error.message ?: "Unknown error")))
                        status = "Check provider key and backend configuration."
                    } finally {
                        busy = false
                    }
                }
            }
        }, enabled = !busy && prompt.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Thinking…" else "Send") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("This chat cannot send email, publish, delete or change external data. Sensitive actions require a separate approval workflow.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
