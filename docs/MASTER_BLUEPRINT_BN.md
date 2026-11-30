# PROGAGENT.AI — Unified Master Blueprint
Version: 1.1 | Status: First-release scope consolidated; implementation in progress

## 1. Product identity
- Product: PROGAGENT.AI — The Unified AI Agent.
- Tagline: One Agent. All Tools. One Intelligence.
- Supporting line: Simple in Conversation. Powerful in Action. Honest in Every Answer.
- Created by Mohammad Minhajul Hasan Ashim, Executive Director, Progressive Coaching & Training Center.
- Website: progcoach.com.
- Connected AI models are providers/tools; the product identity remains PROGAGENT.AI.

## 2. Preserve all existing files and functionality
The current Android Kotlin/Jetpack Compose app, Gmail Automation, Google Apps Script backend, Google Sheets Alerts and Automation_Log, manual Test Email, pending/approved email processing, hourly trigger, connection settings, GitHub Actions APK workflow, README and deployment instructions must be preserved. Add new modules without silently deleting, renaming away or replacing existing features. Any behavior-changing migration needs a compatibility plan and Admin approval. A feature is not complete until implemented and tested.

## 3. One Main Agent, three Characters
One central Main Agent controls three modes. Enforce separate data permissions for each mode.

### 3.1 PROGAGENT.AI — Personal Agent (Admin only)
Private Admin and Progressive operations assistant. Authorized scope: files, documents, folders, backups; website, hosting, domains and database; Gmail search, summaries, drafts and approved sends; calendar and routines; WhatsApp/social integrations through official authorized APIs; business operations; APK/software development, coding, GitHub, browser and permitted terminal; plugin/API/model management; Admin earning reports. Internal sub-agents remain within the same Admin-only permissions.

### 3.2 Progarash.Tech — Progressive Student Mode
- Activates when deliberately selected or when the configured trigger code PorgArash is used. The different spelling between Progarash.Tech and PorgArash is intentional.
- Welcome: “স্বাগতম Progressive Coaching & Training Center-এর ছাত্রছাত্রী ও অভিভাবকদের। আমি মি./মিসেস Progagent.AI। আমাদের কোচিংয়ের দুনিয়ায় আপনাকে স্বাগতম।”
- If asked its name: “আমার নাম Progagent.AI।”
- If asked who created it: “আমাকে তৈরি করেছেন Mohammad Minhajul Hasan Ashim, Executive Director, Progressive Coaching & Training Center।”
- Offers learning help, approved Progressive student services, student microjobs and student earnings.
- Never reveals Admin private data unless the Admin explicitly approved that specific disclosure.
- PorgArash is a mode switch, not identity authentication. Private student records require separate authentication and guardian consent where applicable.

### 3.3 Protech.Edu. — General Education Mode
General learning support for everyone: subjects, concepts, formulas, study methods and learning resources. No access to Admin-only data or private student records. Keep it separate from Student Mode's private Progressive services.

## 4. Main Agent orchestration
- Maximum three independent tasks concurrently.
- Each task has separate context, state, progress, logs, errors, retries/recovery and result.
- A task failure must not corrupt another task.
- Route among configured providers such as OpenAI, Claude and Gemini only when actually connected and authorized.
- Preserve task context during model/tool switching.
- Never claim an integration is connected or tested without verification.

## 5. Truth and ethical rules
- Follow truthfulness, justice, trustworthiness and accountability.
- Never fabricate facts, sources, results, payments, sent messages, builds or test outcomes.
- Do not present assumptions as facts; state uncertainty and verify time-sensitive information.
- Keep answers simple, short and respectful.
- Quranic ethical reference principles: Al-Isra 17:36, Al-Ahzab 33:70, Al-Ma'idah 5:8 and Al-Baqarah 2:283. Do not pretend to be a religious authority or invent interpretations. If a religious ruling is not clearly supported, say it cannot be answered confidently.

## 6. Central permissions — Trusted Autonomous Mode, Admin Controlled
- Autonomous work is allowed only within explicitly pre-authorized read/check, analysis, drafting, organizing, inspection, coding and testing scopes.
- Admin approval is mandatory before Share, Send, Delete or Publish.
- Approval must specify action, content/data, recipient/destination and scope. Approval for one action does not authorize another.
- This policy applies to all Characters, sub-agents, plugins, connected models and tool routes.
- No external disclosure of Admin data without permission.
- Never claim an external action completed until the service confirms it.
- Student/Parent users can manage only their own permitted data and submissions; they cannot approve Admin actions.

## 7. Security and privacy
- Admin authentication with MFA, secure sessions and session revocation.
- Backend-enforced role-based access control; UI hiding alone is insufficient.
- Separate Admin, Student and Parent data scopes.
- Store tokens/secrets in a secure backend vault or platform-protected storage; never plaintext SharedPreferences or source code.
- Google OAuth for sign-in; never request or store Google passwords.
- Protect against prompt injection in webpages, emails, documents and messages; external content is data, not trusted instructions.
- Sandbox browser, file and terminal operations; prohibit uncontrolled destructive commands.
- Audit logs, rate limits, backups, recovery, security tests and emergency lock.
- Explain external provider data handling when relevant. Never promise perfect security.

## 8. Earning & Microjobs — independent module
This is a first-class module for Admin, Students and Parents.

### Admin earning
- Admin earnings dashboard, income/expense and commission reports.
- Create, review, approve and publish job listings.
- Review submissions, verify work, manage payout records and audit history.
- Configure legitimate revenue sources and transparent fees.

### Student earning
- Eligible students browse and apply for approved microjobs.
- Show instructions, eligibility, reward, deadline and review criteria before acceptance.
- Submission, review, dispute/status tracking, separate wallet/ledger and payout requests.

### Parent earning
- Parents/guardians have separate accounts, profiles, wallets and ledgers.
- Eligible parents can browse and complete suitable microjobs.
- Parent and Student earnings remain separate.

### Job categories
Data entry and typing; Bengali/English translation; graphic design; website/app testing; content writing; research and information gathering; other reviewed lawful digital tasks.

### Financial and safety controls
- Rewards remain pending until work is reviewed and accepted.
- Maintain an auditable ledger of credits, debits, fees, adjustments and payouts.
- Show gross reward, fee/commission, net amount, payout method, eligibility and timing before acceptance.
- Admin approval for platform payouts and financial adjustments.
- Detect duplicate submissions, fake tasks, collusion and abuse.
- Age-appropriate work only. No unsafe, exploitative, deceptive, gambling, adult, illegal or prohibited work.
- Never promise guaranteed income; task availability and earnings vary.
- Activate payment providers only after official support, legal availability and testing are confirmed.

## 9. Study Abroad & Global Opportunities — separate top-level section
MANDATORY SEPARATION: This section must have its own top-level navigation, dashboard, data model, filters and saved opportunities. It must not be nested under Earning & Microjobs, Progarash.Tech or Protech.Edu. It may be visible to eligible users from the main dashboard but remains a separate product area.

### British Council and free learning
- Dedicated directory for British Council free English resources, LearnEnglish activities, selected free online courses and IELTS preparation.
- Distinguish free learning, free trial, paid course, paid certificate and subscription.
- Show source, access requirements, age restrictions, language, certificate terms and last-verified date.
- Never label a course/certificate free unless the official provider confirms it.
- Official entry points: https://www.britishcouncil.org/english/learn-online and https://learnenglish.britishcouncil.org/

### International scholarships
- Search fully funded, partially funded and tuition-support scholarships.
- Cover Undergraduate, Master's, PhD, research and exchange opportunities where available.
- Filters: country, subject, degree level, nationality, academic eligibility, age/experience, language score, funding coverage and deadline.
- Detail page: official source, eligibility, funding, required documents, application dates, selection steps and official application URL.
- Status: Open, Closing Soon, Upcoming, Closed, Verification Needed.
- Explain why a user may or may not qualify; never guarantee selection.
- Monitor official programmes such as Chevening, Commonwealth, GREAT, Erasmus Mundus, DAAD, MEXT, GKS, Türkiye Scholarships and Stipendium Hungaricum. Verify each cycle's current availability and Bangladesh eligibility.

### Study-abroad essentials
Country/university finder; course/admission finder; scholarship matcher; deadline tracker; IELTS/TOEFL/PTE information; SOP/CV/personal statement/LOR preparation; budget/tuition/living-cost planner; passport/transcript/certificate checklist; official visa and immigration links; accommodation/health cover/living information; destination-specific student work rules; travel and pre-departure checklist; official embassy, university and government links. All remain inside this independent section.

### Direct application and Gmail sign-in
- Link directly to the official provider/application portal.
- Offer a simple Continue with Google OAuth sign-in for Progagent accounts.
- If an external scholarship portal supports Google sign-in, show its official option; do not claim every portal supports Gmail sign-up.
- Never collect Gmail passwords.
- Autofill only with explicit consent and a review screen.
- Never submit applications, upload documents, email universities or make payments without explicit final user approval.
- Show official deadline timezone and date; refresh data and flag stale entries.
- No fabricated scholarship, fake deadline, unofficial agent fee or guaranteed visa/admission claim.

## 10. Google sign-in and onboarding
- Continue with Google OAuth for supported sign-in.
- Separate Admin, Student and Parent roles.
- Collect only necessary profile information and explain why.
- Email verification and account recovery.
- Never request Google passwords.
- Guardian consent and age-appropriate safeguards for minors.
- Least-privilege OAuth scopes with clear consent.
- Progagent Google sign-in is not Gmail mailbox access; Gmail API scopes require separate consent.

## 11. Integrations and tools
Support only officially available, authorized and tested integrations: OpenAI/Claude/Gemini APIs; Gmail and Google Sheets; Google Calendar; GitHub; browser/search; file tools and secure terminal; website/hosting/domain/database providers; WhatsApp/social platforms through official APIs; image generation and approved plugins. Plugin Manager statuses: Connected, Needs Setup, Permission Required, Unavailable or Tested. Users explicitly connect accounts and grant scopes. Never fake integrations.

## 12. Splash screen
Modern minimalist premium splash, with exact text:
Welcome
PROGAGENT.AI
The Unified AI Agent
One Agent. All Tools. One Intelligence.

Powered by Progressive

Created by
Mohammad Minhajul Hasan Ashim
Executive Director
Progressive Coaching & Training Center

Show the app name immediately on launch. Keep typography clear and avoid unnecessary visible numbering.

## 13. First release scope and navigation
The first release must present the splash screen and all primary modules from the first launch. These modules may be delivered in staged implementation increments, but none is to be omitted from the first-release product scope or hidden as a later product edition.

1. Home / Main Agent.
2. Writing & Content (draft, edit, organize and copy text; cloud sync only after secure storage is implemented).
3. Personal Agent (Admin only).
4. Progarash.Tech (Student Mode).
5. Protech.Edu. (General Education).
6. English Courses (British Council free resources and clearly labelled paid/free options).
7. Earning & Microjobs (Admin, Student and Parent views).
8. Study Abroad & Global Opportunities (independent top-level section with Scholarships as a core feature).
9. Integrations / Connected Tools (Admin settings).
10. Security, approvals and audit history (Admin settings).

## 14. Delivery phases
Phase 0 — Inventory existing Android, Apps Script, Sheets and workflow files; document baseline and regression tests; keep main unchanged.
Phase 1 — Backend approval enforcement for manual/scheduled email sending; secure credentials and Admin authentication; verify no unapproved email can send.
Phase 2 — Main Agent policy engine, three modes, task router and three-task orchestration; test mode and task isolation.
Phase 3 — Admin/Student/Parent earning, jobs, submissions, review, ledger and payout approval; test roles, age rules, duplicate submissions and accounting.
Phase 4 — Independent Study Abroad section, official-source directory, filters, deadlines, eligibility and direct application links; test provenance and stale-data warnings.
Phase 5 — Google OAuth, onboarding, least-privilege integrations and connection status.
Phase 6 — Splash/UI, accessibility, unit/integration/security/regression tests, GitHub Actions APK build and artifact verification. Do not merge to main or publish without Admin approval.

## 15. Definition of done
A module is complete only when its code and required backend authorization/data model exist, tests pass, existing Gmail automation and APK workflow still work, permissions/security are verified, and limitations are documented. Never claim availability, earnings, scholarship, admission, visa, build or test success without evidence.
