package com.progressive.gmailautomation

import android.util.Base64
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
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

private enum class AccountEntryMode { SIGN_UP, LOG_IN }

@Composable
fun AuthGate() {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }
    val client = remember {
        OkHttpClient.Builder()
            .callTimeout(10, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }
    val scope = rememberCoroutineScope()
    val sessionPrefs = remember { context.getSharedPreferences("progagent_session", 0) }
    var restoringSession by remember { mutableStateOf(true) }
    var entryMode by remember { mutableStateOf(AccountEntryMode.SIGN_UP) }
    var selectedRole by remember { mutableStateOf("STUDENT") }
    var ageGroup by remember { mutableStateOf("UNDER_18") }
    var guardianConsent by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<AuthUser?>(null) }
    var sessionToken by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Create your account or sign in securely with Google.") }
    var adminSection by remember { mutableStateOf("AGENT") }

    val configured = BuildConfig.GOOGLE_WEB_CLIENT_ID.contains(".apps.googleusercontent.com") &&
        !BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_") &&
        BuildConfig.AUTH_API_BASE_URL.startsWith("https://") &&
        !BuildConfig.AUTH_API_BASE_URL.contains("YOUR_AUTH_API_HOST")

    LaunchedEffect(configured) {
        val savedToken = sessionPrefs.getString("token", null)
        if (configured && !savedToken.isNullOrBlank()) {
            val cachedEmail = sessionPrefs.getString("email", "").orEmpty()
            val cachedName = sessionPrefs.getString("name", "").orEmpty()
            val cachedRole = sessionPrefs.getString("role", "").orEmpty()
            if (cachedEmail.isNotBlank() && cachedRole in setOf("ADMIN", "STUDENT", "PARENT")) {
                sessionToken = savedToken
                user = AuthUser(
                    email = cachedEmail,
                    name = cachedName,
                    role = cachedRole,
                    isMinor = sessionPrefs.getBoolean("isMinor", false)
                )
                try {
                    val result = withContext(Dispatchers.IO) {
                        val request = Request.Builder()
                            .url(BuildConfig.AUTH_API_BASE_URL.trimEnd('/') + "/auth/me")
                            .header("Authorization", "Bearer $savedToken")
                            .get()
                            .build()
                        client.newCall(request).execute().use { response ->
                            response.code to (response.body?.string().orEmpty())
                        }
                    }
                    if (result.first == 200) {
                        val profile = JSONObject(result.second).getJSONObject("user")
                        val restored = AuthUser(
                            email = profile.optString("email"),
                            name = profile.optString("name"),
                            role = profile.optString("role"),
                            isMinor = profile.optBoolean("isMinor")
                        )
                        user = restored
                        sessionPrefs.edit()
                            .putString("email", restored.email)
                            .putString("name", restored.name)
                            .putString("role", restored.role)
                            .putBoolean("isMinor", restored.isMinor)
                            .apply()
                    } else if (result.first == 401) {
                        sessionPrefs.edit().clear().apply()
                        sessionToken = null
                        user = null
                    }
                } catch (_: Exception) {
                    // Keep the cached session during temporary network outages.
                }
            } else {
                sessionPrefs.edit().clear().apply()
            }
        }
        restoringSession = false
    }

    fun signIn() {
        if (!configured) {
            message = "Setup required: configure GOOGLE_WEB_CLIENT_ID and AUTH_API_BASE_URL in Gradle properties."
            return
        }
        if (entryMode == AccountEntryMode.SIGN_UP &&
            ageGroup == "UNDER_18" && selectedRole != "STUDENT") {
            message = "Under-18 accounts must use Student mode."
            return
        }
        if (entryMode == AccountEntryMode.SIGN_UP &&
            ageGroup == "UNDER_18" && !guardianConsent) {
            message = "Please confirm that your parent or guardian has reviewed this account setup."
            return
        }

        busy = true
        message = if (entryMode == AccountEntryMode.SIGN_UP) "Opening secure account creation…" else "Opening secure sign-in…"
        scope.launch {
            try {
                val nonceBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
                val nonce = Base64.encodeToString(
                    nonceBytes,
                    Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
                )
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
                    .put("authIntent", if (entryMode == AccountEntryMode.SIGN_UP) "SIGN_UP" else "SIGN_IN")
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
                        if (!response.isSuccessful) {
                            val error = try {
                                JSONObject(text).optString("error", "Authentication was rejected.")
                            } catch (_: Exception) {
                                "Authentication was rejected."
                            }
                            throw IllegalStateException(error)
                        }
                        text
                    }
                }
                val response = JSONObject(responseText)
                val profile = response.getJSONObject("user")
                val newToken = response.getString("token")
                val signedInProfile = AuthUser(
                    email = profile.optString("email"),
                    name = profile.optString("name"),
                    role = profile.optString("role"),
                    isMinor = profile.optBoolean("isMinor")
                )
                sessionToken = newToken
                user = signedInProfile
                sessionPrefs.edit()
                    .putString("token", newToken)
                    .putString("email", signedInProfile.email)
                    .putString("name", signedInProfile.name)
                    .putString("role", signedInProfile.role)
                    .putBoolean("isMinor", signedInProfile.isMinor)
                    .apply()
                message = "You're signed in securely."
            } catch (error: Exception) {
                message = error.message?.take(240) ?: "Google sign-in could not be completed."
            } finally {
                busy = false
            }
        }
    }

    fun signOut(switchGoogleAccount: Boolean = false) {
        val token = sessionToken
        sessionToken = null
        user = null
        sessionPrefs.edit().clear().apply()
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
                // The local session is cleared even if server revocation cannot be reached.
            }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Provider state clearing is best-effort.
            }
            message = if (switchGoogleAccount) "Choose the Google account you want to use." else "You have signed out."
            busy = false
            if (switchGoogleAccount) signIn()
        }
    }

    val signedInUser = user
    if (restoringSession) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.CircularProgressIndicator()
                Text("Restoring your secure session…", modifier = Modifier.padding(top = 12.dp))
            }
        }
    } else if (signedInUser == null) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(18.dp))
                Text("PROGAGENT.AI", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Your learning and productivity workspace",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(26.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.fillMaxWidth().padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            if (entryMode == AccountEntryMode.SIGN_UP) "Create your account" else "Welcome back",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (entryMode == AccountEntryMode.SIGN_UP)
                                "Sign up once to access your personal PROGAGENT.AI workspace."
                            else
                                "Sign in to continue to your saved account and learning dashboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = { entryMode = AccountEntryMode.SIGN_UP; message = "Create a new account with Google." },
                                modifier = Modifier.weight(1f)
                            ) { Text("Sign up", color = if (entryMode == AccountEntryMode.SIGN_UP) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                            TextButton(
                                onClick = { entryMode = AccountEntryMode.LOG_IN; message = "Sign in with the Google account you registered with." },
                                modifier = Modifier.weight(1f)
                            ) { Text("Log in", color = if (entryMode == AccountEntryMode.LOG_IN) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                        }

                        if (entryMode == AccountEntryMode.SIGN_UP) {
                            HorizontalDivider()
                            Text("I am joining as", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedRole == "STUDENT", onClick = { selectedRole = "STUDENT" })
                                Text("Student")
                                RadioButton(selected = selectedRole == "PARENT", onClick = { selectedRole = "PARENT"; ageGroup = "18_PLUS"; guardianConsent = false })
                                Text("Parent")
                            }
                            Text("Age group", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = ageGroup == "UNDER_18",
                                    onClick = { ageGroup = "UNDER_18"; selectedRole = "STUDENT"; guardianConsent = false }
                                )
                                Text("Under 18")
                                RadioButton(
                                    selected = ageGroup == "18_PLUS",
                                    onClick = { ageGroup = "18_PLUS"; guardianConsent = false }
                                )
                                Text("18 or older")
                            }
                            if (ageGroup == "UNDER_18") {
                                Row(verticalAlignment = Alignment.Top) {
                                    Checkbox(
                                        checked = guardianConsent,
                                        onCheckedChange = { guardianConsent = it }
                                    )
                                    Text(
                                        "My parent or guardian has reviewed and agreed to this account setup.",
                                        modifier = Modifier.padding(top = 10.dp),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    "This is an in-app acknowledgement, not independent verification of a guardian's identity.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { signIn() },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (busy) "Please wait…" else "Continue with Google")
                        }
                        Text(
                            "Use your verified Gmail account. New users create an account; returning users sign in.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (busy) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(message, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "By continuing, you agree to use PROGAGENT.AI responsibly. Your Google password is never shared with or stored by this app.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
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
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = adminSection == "AGENT", onClick = { adminSection = "AGENT" }, label = { Text("Personal Agent") })
                FilterChip(selected = adminSection == "GMAIL", onClick = { adminSection = "GMAIL" }, label = { Text("Gmail Automation") })
            }
            if (adminSection == "AGENT") AdminAgentChatScreen(sessionToken = sessionToken.orEmpty())
            else AutomationScreen(sessionToken = sessionToken.orEmpty())
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    OutlinedButton(onClick = { signOut(switchGoogleAccount = true) }, enabled = !busy) {
                        Text("Switch Google Account")
                    }
                    OutlinedButton(onClick = { signOut() }, enabled = !busy) { Text("Sign out") }
                }
            }
            HorizontalDivider()
            LearningDashboard(
                name = signedInUser.name,
                email = signedInUser.email,
                role = signedInUser.role
            )
        }
    }
}
