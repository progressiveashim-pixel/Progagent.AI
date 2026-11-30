plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val googleWebClientId = project.findProperty("GOOGLE_WEB_CLIENT_ID") as String?
    ?: "YOUR_WEB_CLIENT_ID.apps.googleusercontent.com"
val authApiBaseUrl = project.findProperty("AUTH_API_BASE_URL") as String?
    ?: "https://YOUR_AUTH_API_HOST"

android {
    namespace = "com.progressive.gmailautomation"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.progressive.gmailautomation"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
        buildConfigField("String", "AUTH_API_BASE_URL", "\"$authApiBaseUrl\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
