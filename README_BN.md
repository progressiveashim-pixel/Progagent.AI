# PROGAGENT.AI — Android app and role-secured authentication

This repository currently contains the Android app, the legacy Google Apps Script Gmail automation, and a Node.js authentication API. The authentication feature is implemented on the `feat/issue-1-google-auth` branch and is not yet a production deployment.

## What Issue #1 adds

- Google Sign-In through Android Credential Manager.
- Backend verification of Google ID tokens, including audience, issuer/signature/expiry verification by Google's auth library, verified email, and the per-request nonce.
- Server-assigned `ADMIN`, `STUDENT`, and `PARENT` roles. New users cannot select Admin; Admin is granted only to emails explicitly listed in the backend's `ADMIN_EMAILS`.
- Eight-hour revocable sessions, server-side role checks, and sign-out.
- Admin-only access to the existing Gmail automation screen and Admin Personal Agent capability endpoint.
- Approval queue for `SHARE`, `SEND`, `DELETE`, and `PUBLISH`. Requests remain pending until an Admin reviews them; requesters cannot approve their own requests.
- Under-18 onboarding requires the Student role and guardian consent acknowledgement. Returning accounts do not have to repeat onboarding.

## 1. Deploy the authentication API

Use a Node.js 20+ host with HTTPS and persistent storage for the SQLite database.

Required environment variables:

| Variable | Purpose |
| --- | --- |
| `GOOGLE_WEB_CLIENT_ID` | Google OAuth **Web application** client ID used as the ID-token audience |
| `SESSION_SECRET` | Random secret of at least 32 characters; keep it private |
| `ADMIN_EMAILS` | Must be exactly `Progressiveashim@gmail.com` (case-insensitive); no additional Admin addresses are accepted |
| `DATABASE_PATH` | Optional path on persistent storage for the SQLite database |
| `PORT` | Optional server port; defaults to 8080 |
| `ALLOWED_ORIGINS` | Optional comma-separated web origins; native Android calls do not require CORS |

Set the Admin allowlist to this exact value in the hosting environment:

```text
ADMIN_EMAILS=Progressiveashim@gmail.com
```

The server refuses to start if this variable is missing or contains any additional address. All other Gmail accounts can only receive the existing `STUDENT` or `PARENT` roles.

From the `backend-auth` directory run:

```bash
npm install
npm test
npm start
```

The API health check is `GET /health`. Do not deploy without HTTPS. Back up the persistent database and rotate `SESSION_SECRET` if it is exposed.

## 2. Configure Google OAuth

In Google Cloud Console, configure the OAuth consent screen and create:
1. A **Web application** OAuth client. Put its client ID in `GOOGLE_WEB_CLIENT_ID` on the backend and in the Android Gradle property below.
2. An **Android** OAuth client using package name `com.progressive.gmailautomation` and the SHA-1 certificate fingerprint for each signing certificate (debug and release).

To obtain the local debug fingerprint, run:

```bash
gradle signingReport
```

Use the Google Cloud project's OAuth client configuration for the Android package name and SHA-1 fingerprint. Never put a client secret or the backend `SESSION_SECRET` in the Android app or repository.

## 3. Configure the Android app

Set these properties in your **user-level** Gradle properties file (not in the repository). Empty values are used when either property is absent, and sign-in remains disabled until both are configured:

```properties
GOOGLE_WEB_CLIENT_ID=YOUR_WEB_CLIENT_ID.apps.googleusercontent.com
AUTH_API_BASE_URL=https://your-auth-api.example.com
```

Open the project in Android Studio, sync Gradle, and build the app. The app uses Credential Manager and sends the Google ID token to the API over HTTPS. The backend, not the Android UI, decides the account role.

## 4. Protect the Gmail Apps Script

Deploy `backend/Code.gs` as a Google Apps Script Web App. In Apps Script → Project Settings → Script Properties, set:

- `AUTH_API_URL`: the base URL of the deployed authentication API (without a trailing slash).
- `SPREADSHEET_ID`: the ID of the spreadsheet containing the `Alerts` sheet.

The Apps Script calls `POST /auth/introspect` for every mobile request and proceeds only when the session is valid and the server confirms the `ADMIN` role. The old shared API key field has been removed from the Android flow. Scheduled Gmail rows are sent only when the fifth `Approval` column is explicitly set to `APPROVED`.

For the hourly trigger, run `installHourlyTrigger` once in the Apps Script editor and authorize it. The scheduled trigger runs under the script owner's authorization; keep Apps Script project access restricted to trusted maintainers.

## 5. Role and approval API

- `POST /auth/google`: exchange a Google ID token for an app session.
- `GET /auth/me`: current account profile.
- `POST /auth/signout`: revoke the current session.
- `GET /admin/agent`: Admin-only Personal Agent capability check.
- `POST /actions/request`: create a pending sensitive-action request.
- `GET /admin/approvals`: Admin-only approval queue.
- `POST /admin/approvals/:id/decision`: Admin-only approve/reject action.
- `POST /auth/introspect`: internal Admin-session check used by Apps Script.

All protected routes require server-issued bearer sessions. Student and Parent accounts cannot access Admin routes even if they alter the app UI.

## Current limitations before production release

- The under-18 guardian step is a consent acknowledgement in the app; it is not an independent identity check of the guardian. Add a verified guardian-consent process if required by the applicable policy or law before enabling under-18 accounts publicly.
- The approval API records and reviews requests. It does not itself execute the requested Share/Send/Delete/Publish operation; connect each approved request to a separately permissioned executor before enabling those actions.
- The Admin Personal Agent endpoint is an authorization gate, not the agent runtime itself.
- Configure the real Google OAuth clients, backend hosting, persistent database, and Apps Script deployment before real-device end-to-end testing.
- Android sign-in and backend authentication require real Google OAuth configuration and cannot be fully verified from source code alone.

## 6. Learning modes added

- `Progarash.Tech` is the Progressive Student Mode and is selected by default for Student accounts.
- `Protech.Edu.` is the General Education Mode and is available to all signed-in learning accounts.
- The student dashboard includes English learning, scholarship information, age-safe skills/project exploration, and a separate **Study Abroad & Global Opportunities** section.
- The splash screen displays the approved PROGAGENT.AI branding and creator credit.

## 7. PR #4 learning-mode behavior and verification

The learning cards are now selected from separate content catalogues:

- **Progarash.Tech** is Student-only and starts by default for the `STUDENT` role. It contains teen-focused English learning, a high-school scholarship application route, and safe project-based digital skills.
- **Protech.Edu.** is available to all signed-in learning accounts. It has broader English resources, scholarship routes for different study levels, academic learning and technology learning. The adult LearnEnglish account registration age rule is stated on the card; no age restriction is bypassed.
- **Study Abroad & Global Opportunities** remains a separate section outside both mode-specific card lists.

Scholarship cards link to the official provider pages and ask applicants to check current eligibility and deadlines there; dates are not hardcoded into the app. The student project link is described as learning/portfolio activity, not a promise of paid work.

See [PR4_VERIFICATION.md](docs/PR4_VERIFICATION.md) for acceptance checks, build/test commands and the owner-controlled Google OAuth, backend and Apps Script end-to-end checklist.


## 8. Admin AI Agent API (new, server-side keys required)

The Admin-only agent API is mounted under `/admin/agent` and uses the same verified Admin session as the Gmail automation controls.

- `POST /admin/agent/chat`: choose `gemini` or `claude` and send up to 20 bounded messages. Provider keys stay on the backend.
- `GET /admin/agent/conversations` and `GET /admin/agent/conversations/:id`: list and retrieve the Admin's saved chat history.
- `GET /admin/agent/memory`, `POST /admin/agent/memory`, `DELETE /admin/agent/memory/:id`: explicit, user-managed memory notes. Notes are added to later AI chat context and can be deleted.
- `POST /admin/agent/schedules`, `GET /admin/agent/schedules`, `POST /admin/agent/schedules/:id/cancel`: create, list and cancel scheduled-task drafts.

Set `GEMINI_API_KEY` and/or `ANTHROPIC_API_KEY` in the backend hosting environment. Optional `CLAUDE_MODEL` selects the Claude model. Never add provider keys to Android BuildConfig, the app, or Git.

**Important limits:** schedules are stored as `PENDING_APPROVAL` drafts; there is no scheduler/worker executing them yet. AI chat cannot send Gmail, change Sheets, delete files, publish content or perform other external actions. Such actions still require a separately implemented and approved executor. Conversation history and memory are Admin-only.
