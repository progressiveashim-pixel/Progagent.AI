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
        setContent { MaterialTheme { AutomationScreen() } }
    }
}

@Composable
fun AutomationScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("automation", 0) }
    var endpoint by remember {
        // Remove any API key saved by an older app version.
        prefs.edit().remove("token").apply()
        mutableStateOf(prefs.getString("endpoint", "") ?: "")
    }
    // Keep the API key in memory only; do not write it to SharedPreferences.
    var token by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Progressive automation test") }
    var message by remember { mutableStateOf("This is a test email from Progressive Mail Automation.") }
    var result by remember { mutableStateOf("Configure your Apps Script Web App URL and access key to begin.") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val client = remember { OkHttpClient() }

    fun callApi(action: String, extra: JSONObject = JSONObject()) {
        if (endpoint.isBlank() || token.isBlank()) {
            result = "Please enter the Web App URL and access key."
            return
        }
        prefs.edit().putString("endpoint", endpoint.trim()).apply()
        busy = true
        result = "Working…"
        scope.launch {
            val responseText = withContext(Dispatchers.IO) {
                try {
                    val payload = JSONObject().put("key", token).put("action", action)
                    val keys = extra.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        payload.put(k, extra.get(k))
                    }
                    val body = payload.toString().toRequestBody("application/json".toMediaType())
                    val req = Request.Builder().url(endpoint.trim()).post(body).build()
                    client.newCall(req).execute().use { it.body?.string() ?: "Empty response" }
                } catch (e: Exception) {
                    "Request failed: ${e.message}"
                }
            }
            result = responseText
            busy = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PROGAGENT.AI", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Personal Agent", style = MaterialTheme.typography.headlineMedium)
        Text("Gmail Automation", style = MaterialTheme.typography.titleMedium)
        Text("Control your Google Sheets → Gmail alerts workflow.")

        OutlinedTextField(
            endpoint,
            { endpoint = it },
            label = { Text("Apps Script Web App URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            token,
            { token = it },
            label = { Text("Access key (session only)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                prefs.edit().putString("endpoint", endpoint.trim()).apply()
                callApi("status")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save URL & Check Connection")
        }
        Text(
            "The access key stays in memory for this app session and is not saved in app preferences.",
            style = MaterialTheme.typography.bodySmall
        )

        HorizontalDivider()
        Text("Test Email", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            recipient,
            { recipient = it },
            label = { Text("Recipient email") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            subject,
            { subject = it },
            label = { Text("Subject") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            message,
            { message = it },
            label = { Text("Message") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Button(
            onClick = {
                callApi("testEmail", JSONObject().put("to", recipient).put("subject", subject).put("message", message))
            },
            enabled = !busy && recipient.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Test Email")
        }
        Text(
            "This button sends only the test email you explicitly submit.",
            style = MaterialTheme.typography.bodySmall
        )

        HorizontalDivider()
        Text("Automation Controls", style = MaterialTheme.typography.titleLarge)
        Text(
            "Approval required: in the Google Sheet, set the Status cell to APPROVED only after Admin review. Blank or PENDING rows will not be sent.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = { callApi("processPending") },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Process Approved Sheet Rows")
        }
        OutlinedButton(
            onClick = { callApi("status") },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Refresh Status")
        }

        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Activity / Response", style = MaterialTheme.typography.titleMedium)
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(result, Modifier.padding(12.dp))
        }
        Text(
            "Security: never share your access key. This starter app is not yet a production secure credential vault.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
