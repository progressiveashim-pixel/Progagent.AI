# PROGAGENT.AI — Preserved Product Scope

This scope record preserves the requested product direction. Implemented status is deliberately distinguished from planned work.

## Brand and experience

- Product: PROGAGENT.AI — The Unified AI Agent.
- Splash copy:
  - Welcome
  - PROGAGENT.AI
  - The Unified AI Agent
  - One Agent. All Tools. One Intelligence.
  - Powered by Progressive
  - Created by Mohammad Minhajul Hasan Ashim, Executive Director, Progressive Coaching & Training Center.
- Three characters / modes:
  - PROGAGENT.AI Personal Agent — Admin Only.
  - Progarash.Tech — Progressive Student Mode; PorgArash is the student-mode character.
  - Protech.Edu. — General Education Mode for everyone.
- Keep all existing capabilities, security boundaries and permissions; do not remove or silently rename requested modules.

## Account and access

- Gmail / Google account signup and sign-in with separate Sign up and Log in states.
- New Google accounts are created only through Sign up; returning accounts use Log in. The backend rejects wrong-mode attempts with a clear next step.
- Google is the implemented identity provider; do not display email/password login as available until a secure backend flow is implemented.
- Backend-verified Google identity; server-assigned roles: ADMIN, STUDENT and PARENT.
- Admin role must remain allowlist-controlled on the backend.
- Personal Agent and Gmail automation are Admin-only.
- Student and Parent accounts must not gain Admin privileges by changing the UI.
- Sign-out, Google account switching, revocable sessions and approval controls.

## Existing automation capabilities to preserve

- AI Chat.
- Gemini and Claude model options.
- Gmail automation, OAuth-based authentication and test email.
- Google Sheets integration.
- Logs and dashboard.
- Start / stop controls.
- Memory.
- Scheduling.
- Sensitive-action approval system.
- Personal Agent runtime and tool/plugin integration (Admin-only).

## Learning and opportunity modules

- English Course.
- British Council free learning resources, with age-appropriate LearnEnglish Teens entry for ages 13–17.
- Scholarship listings with official information and direct official application links.
- Earning & Skills: only verified, age-appropriate and guardian-approved opportunities; do not promise income or send minors to adult-only gig platforms.
- **Study Abroad & Global Opportunities** remains a separate section, not merged into Scholarship or English Course.

## Current implementation snapshot

- Implemented on this branch: splash screen, Google authentication integration from the base branch, role-gated Admin Gmail automation, Progarash.Tech / Protech.Edu mode switch for non-Admin accounts, English resource link, one currently open high-school scholarship link, student project / portfolio learning link, and a distinct Study Abroad section with official USA and UK guidance links.
- Existing on base branch: backend role authorization, revocable sessions, Admin approval queue, and Gmail Apps Script Admin-session checks.
- Implemented in the latest PR branch: Admin-only Gemini / Claude chat API (server-side provider keys), Admin-owned conversation history, explicit editable memory notes injected into chat context, and scheduled-task drafts with cancellation. These APIs are backend-only; the Android Admin UI has not yet been connected to them.\n- Still not implemented: automatic schedule execution/worker, Gmail/Sheets tool execution from AI chat, full Personal Agent multi-tool runtime, production-ready logs/dashboard, complete scholarship directory, complete earning-opportunity verification workflow, and full Study Abroad country/university application workflows.
- Not yet production-ready: real OAuth client IDs, backend HTTPS deployment with persistent database, Apps Script deployment and Google Sheet configuration, independent guardian-consent verification, and end-to-end real-device testing.

## Safety and trust requirements

- Never expose the Admin Personal Agent to Student or Parent roles.
- Never send scheduled emails unless the row has explicit approval.
- Keep secrets out of the Android source and repository.
- External scholarship and study-abroad data must show provider, eligibility, age restrictions, deadline, country and official apply URL; verify before listing.
- Do not present free learning resources as paid certificates or structured paid courses.

## PR #4 learning-mode acceptance behavior

- Progarash.Tech and Protech.Edu. render different resource catalogues, not only different headings.
- Progarash.Tech is Student-only and defaults for the server-assigned STUDENT role.
- Protech.Edu. is the default and only selectable mode for Parent accounts.
- Scholarship routes use official application pages and do not embed cycle deadlines in app copy.
- Student project learning does not claim or promise income.
- Study Abroad & Global Opportunities is a separate collection, outside both mode-specific catalogues.
- LearningContentCatalogTest records the catalogue separation and the separate Study Abroad collection.
