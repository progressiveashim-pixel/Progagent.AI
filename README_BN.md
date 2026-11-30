# Progressive Gmail Automation — Android project + Google Apps Script

এই প্যাকেজে Android Studio project এবং Google Apps Script backend আছে। **এটি এখনো compiled APK নয়**; Android SDK/Gradle দিয়ে build করতে হবে এবং Google backend আপনার অ্যাকাউন্টে deploy করতে হবে।

## 1) Google Sheet তৈরি
একটি Google Sheet খুলে দুটি tab রাখুন:
- `Alerts`: প্রথম সারিতে `To | Subject | Message | Status`
- `Automation_Log`: backend নিজে না থাকলে তৈরি করবে।

প্রতিটি নতুন alert-এর জন্য Alerts-এ একটি row দিন। Status ফাঁকা রাখুন। সফল হলে `SENT` হবে।

## 2) Apps Script backend deploy
1. Google Sheet → Extensions → Apps Script.
2. `backend/Code.gs`-এর কোড paste করুন।
3. Project Settings → Script Properties-এ যোগ করুন:
   - `API_KEY`: নিজের তৈরি দীর্ঘ random secret
   - `SPREADSHEET_ID`: Sheet URL-এর `/d/` ও `/edit`-এর মাঝের অংশ
4. Deploy → New deployment → Web app.
5. Execute as: **Me**. Who has access: **Anyone** (API key check is enforced in code).
6. Deploy করে `/exec` URL কপি করুন।
7. প্রথমবার `MailApp` permission চাইলে নিজের Google account দিয়ে authorize করুন।

**সতর্কতা:** Web app URL ও API key গোপন রাখুন। APK-তে key সংরক্ষণ করলে তা উচ্চ-নিরাপত্তার secret vault নয়। প্রয়োজনে API key rotate করুন।

## 3) Android APK build
GitHub Actions-এ push হলে workflow স্বয়ংক্রিয়ভাবে debug APK build করবে। সফল build-এর APK GitHub Actions run-এর **Artifacts** থেকে পাওয়া যাবে।
স্থানীয়ভাবে Android Studio-তে project folder open করে Gradle sync এবং Build → Build Bundle(s) / APK(s) → Build APK(s) করেও APK তৈরি করা যায়।

## 4) App setup
অ্যাপ খুলে Apps Script `/exec` URL এবং একই API key দিন → Save & Check Connection.
তারপর Test Email পাঠান অথবা Process Pending Sheet Rows চাপুন।

## 5) Hourly automation
Apps Script editor-এ `installHourlyTrigger` function একবার Run করুন। Permission authorize করুন। এরপর প্রতি ঘণ্টায় pending row প্রসেস হবে।

## Limitations
- This starter sends plain-text email.
- Android app's manual actions and Apps Script hourly trigger are separate.
- Apps Script quotas and Google account policies apply.
- This is a starter project, not a production OAuth-based multi-user service.
- The app stores its access key in local app preferences; do not treat it as a secure vault.
