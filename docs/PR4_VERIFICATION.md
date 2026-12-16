# PR #4 verification checklist

This checklist records what can be verified from source/CI and what still requires owner-controlled deployment credentials or a real device. A passing CI build is not proof of live Google OAuth.

## Learning-mode acceptance checks

- [ ] A STUDENT account opens in Progarash.Tech by default.
- [ ] A Student can switch to Protech.Edu.; the visible learning cards and resource URLs change.
- [ ] Progarash.Tech shows teen-focused English practice, the official high-school scholarship route, and safe project-based skills learning.
- [ ] Protech.Edu. shows general English materials, multi-level scholarship routes, broad academic learning and technology learning.
- [ ] A PARENT account opens in Protech.Edu.; Progarash.Tech is not selectable.
- [ ] Study Abroad & Global Opportunities remains a distinct section in both modes.
- [ ] No learning card claims that a project link guarantees paid work or income.
- [ ] Scholarship cards link to official provider application pages and do not hardcode a deadline that can become stale.

## Automated checks

- [ ] Run Android unit tests: ./gradlew :app:testDebugUnitTest.
- [ ] Run Android debug build: ./gradlew :app:assembleDebug.
- [ ] Run backend tests: cd backend-auth && npm ci && npm test.
- [ ] Confirm CI reports the Android test, Android build and backend test jobs separately.

## Google sign-in end-to-end checks (requires owner configuration)

1. Configure a Google Cloud Web OAuth client and the Android OAuth client for package com.progressive.gmailautomation, including the debug/release signing SHA-1 fingerprints.
2. Set GOOGLE_WEB_CLIENT_ID and AUTH_API_BASE_URL in user-level Gradle properties; do not commit credentials.
3. Deploy backend-auth over HTTPS with persistent storage and the required GOOGLE_WEB_CLIENT_ID, SESSION_SECRET (at least 32 characters) and the repository-documented Admin allowlist.
4. Confirm GET /health responds successfully over HTTPS.
5. On a real Android device with Google Play services, test a new Student account, a Parent account, an existing account, sign-out and account switching.
6. Confirm invalid tokens, invalid nonce, unverified email, non-Gmail account and expired/revoked sessions are rejected.
7. Confirm only the backend allowlisted Admin receives ADMIN; Student and Parent cannot reach Admin endpoints.
8. Deploy the Apps Script and Sheet configuration described in README_BN.md; verify that the Admin Gmail automation status/test-email/pending-row actions still work and non-Admin sessions are rejected.

Do not mark the Google sign-in/deployment checks complete until they have been run against the configured production-like backend and a real device. The app's under-18 guardian step remains an acknowledgement, not independent guardian identity verification.


## Account entry flow update

- The Android entry screen presents separate **Sign up** and **Log in** states with a familiar Google account continuation flow.
- New users choose Student or Parent and complete the age-appropriate onboarding before the server creates the account.
- Under-18 registration is Student-only and requires the in-app guardian acknowledgement; the app clearly states that this is not independent guardian identity verification.
- Returning users choose **Log in**. The backend rejects an unknown Google account in sign-in mode and asks the user to choose Sign up; it rejects duplicate registration and directs existing users to Log in.
- Google is the currently implemented identity provider. Email/password registration is not represented as available.
- Existing server-assigned roles, Admin allowlisting, revocable sessions and Admin-only Gmail automation remain unchanged.
