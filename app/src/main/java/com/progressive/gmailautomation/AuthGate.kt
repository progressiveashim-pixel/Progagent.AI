package com.progressive.gmailautomation

import android.util.Base64
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

private data class AuthUser(
    val email: String,
    val name: String,
    val role: String,
    val isMinor: Boolean
)

@Composable
fun AuthGate() {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }
    val client = remember { OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).connectTimeout(5, TimeUnit.SECONDS).readTimeout(5, TimeUnit.SECONDS).build() }
    val scope = rememberCoroutineScope()
    var selectedRole by remember { mutableStateOf("STUDENT") }
    var ageGroup by remember { mutableStateOf("UNDER_18") }
    var guardianConsent by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<AuthUser?>(null) }
    var sessionToken by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Continue securely with your Google Account.") }

    val configured = BuildConfig.GOOGLE_WEB_CLIENT_ID.contains(".apps.googleusercontent.com") &&
        !BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_") &&
        BuildConfig.AUTH_API_BASE_URL.startsWith("https://") &&
        !BuildConfig.AUTH_API_BASE_URL.contains("YOUR_AUTH_API_HOST")

    fun signIn() {
        if (!configured) {
            message = "Setup required: configure GOOGLE_WEB_CLIENT_ID and AUTH_API_BASE_URL in Gradle properties."
            return
        }
        busy = true
        message = "Opening Google sign-in…"
        scope.launch {
            try {
                val nonceBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
                val nonce = Base64.encodeToString(nonceBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                val googleOption = GetGoogleIdOption.Builder()
                    .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .setNonce(nonce)
                    .setFilterByAuthorizedAccounts(false)
                    .build()
                val request = GetCredentialRequest(listOf(googleOption))
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential
                if (credential !is CustomCredential ||
                    credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    throw IllegalStateException("Google did not return a valid ID-token credential.")
                }
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val payload = JSONObject()
                    .put("idToken", googleCredential.idToken)
                    .put("nonce", nonce)
                    .put("requestedRole", selectedRole)
                    .put("ageGroup", ageGroup)
                    .put("guardianConsent", guardianConsent)
                val responseText = withContext(Dispatchers.IO) {
                    val body = payload.toString().toRequestBody("application/json".toMediaType())
                    val req = Request.Builder()
                        .url(BuildConfig.AUTH_API_BASE_URL.trimEnd('/') + "/auth/google")
                        .post(body)
                        .build()
                    client.newCall(req).execute().use { response ->
                        val text = response.body?.string().orEmpty()
                        if (!response.isSuccessful) throw IllegalStateException(
                            JSONObject(text).optString("error", "Sign-in was rejected by the server.")
                        )
                        text
                    }
                }
                val response = JSONObject(responseText)
                val profile = response.getJSONObject("user")
                sessionToken = response.getString("token")
                user = AuthUser(
                    email = profile.optString("email"),
                    name = profile.optString("name"),
                    role = profile.optString("role"),
                    isMinor = profile.optBoolean("isMinor")
                )
                message = "Signed in securely."
            } catch (error: Exception) {
                message = error.message?.take(240) ?: "Google sign-in could not be completed."
            } finally {
                busy = false
            }
        }
    }

    fun signOut(switchGoogleAccount: Boolean = false) {
        val token = sessionToken
        // Clear the app's local identity immediately; network revocation is best-effort.
        sessionToken = null
        user = null
        guardianConsent = false
        busy = true
        scope.launch {
            try {
                if (!token.isNullOrBlank() && configured) {
                    withContext(Dispatchers.IO) {
                        val body = JSONObject().toString().toRequestBody("application/json".toMediaType())
                        val request = Request.Builder()
                            .url(BuildConfig.AUTH_API_BASE_URL.trimEnd('/') + "/auth/signout")
                            .header("Authorization", "Bearer $token")
                            .post(body)
                            .build()
                        client.newCall(request).execute().close()
                    }
                }
            } catch (_: Exception) {
                // Server revocation is best-effort; the local app session is already cleared.
            }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Provider state clearing is best-effort and must never block local sign-out.
            }
            message = if (switchGoogleAccount) {
                "Choose the Google account you want to use."
            } else {
                "You have signed out."
            }
            busy = false
            if (switchGoogleAccount) signIn()
        }
    }

    val signedInUser = user
    if (signedInUser == null) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("PROGAGENT.AI", style = MaterialTheme.typography.headlineMedium)
                Text("One secure account for your learning workspace", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider(Modifier.padding(vertical = 20.dp))
                Text("Choose account type", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selectedRole == "STUDENT", onClick = { selectedRole = "STUDENT" })
                    Text("Student")
                    RadioButton(selectedRole == "PARENT", onClick = { selectedRole = "PARENT" })
                    Text("Parent")
                }
                Text("Age group", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(ageGroup == "UNDER_18", onClick = { ageGroup = "UNDER_18"; selectedRole = "STUDENT" })
                    Text("Under 18")
                    RadioButton(ageGroup == "18_PLUS", onClick = { ageGroup = "18_PLUS"; guardianConsent = false })
                    Text("18 or older")
                }
                if (ageGroup == "UNDER_18") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = guardianConsent, onCheckedChange = { guardianConsent = it })
                        Text("My parent/guardian has reviewed and agreed to this account setup.")
                    }
                }
                Button(onClick = { signIn() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (busy) "Please wait…" else "Continue with Google")
                }
                Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 12.dp))
                Text(
                    "Privacy: PROGAGENT.AI receives your verified Google email and basic profile details to create your account. App sessions expire after 8 hours and can be revoked when you sign out. Google passwords are never requested or stored.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    } else if (signedInUser.role == "ADMIN") {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(signedInUser.name.ifBlank { "Administrator" }, style = MaterialTheme.typography.titleMedium)
                    Text(signedInUser.email + " • ADMIN", style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    OutlinedButton(onClick = { signOut(switchGoogleAccount = true) }, enabled = !busy) {
                        Text("Switch Google Account")
                    }
                    OutlinedButton(onClick = { signOut() }, enabled = !busy) { Text("Sign out") }
                }
            }
            HorizontalDivider()
            // Existing Gmail automation is shown only after the server has assigned the ADMIN role.
            AutomationScreen(sessionToken = sessionToken.orEmpty())
        }
    } else {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("PROGAGENT.AI", style = MaterialTheme.typography.headlineMedium)
            Text("Welcome, ${signedInUser.name.ifBlank { signedInUser.role.lowercase().replaceFirstChar { it.uppercase() } }}")
            Text("Account: ${signedInUser.email}")
            Text("Role: ${signedInUser.role}")
            Text("Your account is active. Admin-only tools and private Admin data are not available to this role.")
            OutlinedButton(onClick = { signOut(switchGoogleAccount = true) }, enabled = !busy) {
                Text("Switch Google Account")
            }
            OutlinedButton(onClick = { signOut() }, enabled = !busy) { Text("Sign out") }
        }
    }
}
