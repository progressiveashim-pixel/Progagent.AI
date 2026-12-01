package com.progressive.gmailautomation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var splashVisible by remember { mutableStateOf(true) }
                if (splashVisible) ProgressiveSplash { splashVisible = false }
                else AuthGate()
            }
        }
    }
}

@Composable
fun AutomationScreen(sessionToken: String) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("automation", 0) }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "") ?: "") }
    var recipient by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Progressive automation test") }
    var message by remember { mutableStateOf("This is a test email from Progressive Mail Automation.") }
    var result by remember { mutableStateOf("Configure the Apps Script Web App URL to begin.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val client = remember { OkHttpClient() }

    fun callApi(action: String, extra: JSONObject = JSONObject()) {
        if (endpoint.isBlank() || sessionToken.isBlank()) {
            result = "Your Admin session is missing. Please sign out and sign in again."
            return
        }
        prefs.edit().putString("endpoint", endpoint.trim()).apply()
        busy = true
        result = "Working…"
        scope.launch {
            val responseText = withContext(Dispatchers.IO) {
                try {
                    val payload = JSONObject().put("sessionToken", sessionToken).put("action", action)
                    val keys = extra.keys()
                    while (keys.hasNext()) { val k = keys.next(); payload.put(k, extra.get(k)) }
                    val body = payload.toString().toRequestBody("application/json".toMediaType())
                    val req = Request.Builder().url(endpoint.trim()).post(body).build()
                    client.newCall(req).execute().use { it.body?.string() ?: "Empty response" }
                } catch (e: Exception) { "Request failed: ${e.message}" }
            }
            result = responseText
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Progressive", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Gmail Automation", style = MaterialTheme.typography.headlineMedium)
        Text("Control your Google Sheets → Gmail alerts workflow.")
        OutlinedTextField(endpoint, { endpoint = it }, label = { Text("Apps Script Web App URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { prefs.edit().putString("endpoint", endpoint.trim()).apply(); callApi("status") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Save & Check Connection") }
        HorizontalDivider()
        Text("Test Email", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(recipient, { recipient = it }, label = { Text("Recipient email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(message, { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Button(onClick = {
            callApi("testEmail", JSONObject().put("to", recipient).put("subject", subject).put("message", message))
        }, enabled = !busy && recipient.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Send Test Email") }
        HorizontalDivider()
        Text("Automation Controls", style = MaterialTheme.typography.titleLarge)
        Button(onClick = { callApi("processPending") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Process Pending Sheet Rows") }
        OutlinedButton(onClick = { callApi("status") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Refresh Status") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Activity / Response", style = MaterialTheme.typography.titleMedium)
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Text(result, Modifier.padding(12.dp))
        }
        Text("Security: Google sign-in is verified by the backend. Gmail automation requests are accepted only for an active Admin session.", style = MaterialTheme.typography.bodySmall)
    }
}
