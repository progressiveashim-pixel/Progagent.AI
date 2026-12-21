# Google OAuth and Android setup

## Backend deployment (Render)

1. In Render, choose **New → Blueprint** and connect this repository.
2. Render reads the root `render.yaml` and creates the `progagent-auth` web service.
3. When prompted, set `GOOGLE_WEB_CLIENT_ID` to the OAuth **Web application** client ID from Google Cloud. It ends in `.apps.googleusercontent.com`.
4. Wait for the service to become Live. Verify `https://YOUR-RENDER-SERVICE.onrender.com/health` returns JSON with `ok: true`.
5. Copy the service base URL (without `/health`) for the Android build's `AUTH_API_BASE_URL`.

The blueprint generates `SESSION_SECRET` and mounts a persistent disk for the SQLite database. Do not put Google client secrets, API keys, or the session secret in the Android app or Git.

## Google Cloud OAuth clients

- Create a **Web application** OAuth client. Use its client ID for both backend `GOOGLE_WEB_CLIENT_ID` and Android build property `GOOGLE_WEB_CLIENT_ID`.
- Create an **Android** OAuth client for package `com.progressive.gmailautomation`, using the SHA-1 certificate fingerprint of the signing key. For local debug builds, obtain it with `gradle signingReport`; for Play-distributed builds, also register the Play App Signing SHA-1.
- Keep the Web client ID public; never commit a Web client secret.

## GitHub Actions secrets

In repository **Settings → Secrets and variables → Actions**, add:

- `GOOGLE_WEB_CLIENT_ID`: Web application client ID.
- `AUTH_API_BASE_URL`: live Render service URL, e.g. `https://progagent-auth.onrender.com` (use the actual URL Render assigns).

The Android workflow injects these values at build time. If either is absent, it intentionally produces an unconfigured preview APK; Google sign-in will not work in that APK.

## Account roles and age-appropriate setup

New accounts use Student or Parent roles. Under-18 student accounts retain the required parent/guardian acknowledgement in the app and backend. This is not identity verification; do not remove age-appropriate protections. The allowlisted admin account is assigned the Admin role by the backend.

## Splash screen

The app already launches `ProgressiveSplash` before `AuthGate`. It displays the ProgAgent.AI identity, “One Agent. All Tools. One Intelligence.”, PCTC attribution, and creator credit.
