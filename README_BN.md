# PROGAGENT.AI — Android project + Google Apps Script

এই repository-তে বর্তমানে Progressive Gmail Automation-এর Android app এবং Google Apps Script backend রয়েছে। এটি এখনো সম্পূর্ণ Progagent.AI multi-agent platform নয়; পুরোনো Gmail automation ফিচারগুলো রেখে ধাপে ধাপে নতুন Agent architecture যোগ করা হবে।

## 1) Google Sheet তৈরি
একটি Google Sheet খুলে দুটি tab রাখুন:
- `Alerts`: প্রথম সারিতে `To | Subject | Message | Status`
- `Automation_Log`: backend না থাকলে নিজে তৈরি করবে।

প্রতিটি নতুন alert-এর জন্য `Alerts`-এ একটি row দিন। **Admin নিজে যাচাই করে Status ঘরে `APPROVED` লিখলেই** সেটি পাঠানোর উপযোগী হবে। Blank, `PENDING`, বা অন্য কোনো status-এর row পাঠানো হবে না। সফল হলে status `SENT` হবে। ব্যর্থ হলে `ERROR: ...` লেখা হবে; সংশোধনের পর Admin আবার `APPROVED` করতে পারবেন।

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

**গুরুত্বপূর্ণ:** API key ও Web App URL গোপন রাখুন। APK-তে রাখা API key-কে নিরাপদ secret vault হিসেবে ধরা যাবে না। Key প্রকাশ পেলে Script Properties থেকে rotate করুন এবং নতুন key ব্যবহার করুন।

## 3) Android APK build
GitHub Actions-এ push হলে workflow debug APK build করার চেষ্টা করবে। সফল build-এর APK GitHub Actions run-এর Artifacts থেকে পাওয়া যাবে।
স্থানীয়ভাবে Android Studio-তে project folder open করে Gradle sync এবং Build → Build Bundle(s) / APK(s) → Build APK(s) করেও APK তৈরি করা যায়।

## 4) App setup
অ্যাপ খুলে Apps Script `/exec` URL এবং access key দিন → Save & Check Connection.
তারপর Test Email বোতামটি চাপলে ওই নির্দিষ্ট test email পাঠানোর অনুরোধটি Admin-এর সরাসরি manual action হিসেবে গণ্য হবে।
Sheet-এর approved alert পাঠাতে Process Pending Sheet Rows ব্যবহার করুন।

## 5) Hourly automation
Apps Script editor-এ `installHourlyTrigger` function একবার Run করুন। Permission authorize করুন। এরপর প্রতি ঘণ্টায় backend শুধু `APPROVED` status থাকা row-গুলো প্রসেস করবে। Trigger নিজে থেকে blank বা pending row পাঠাতে পারবে না।

## 6) Approval safety update
- Sheet-এর Status `APPROVED` না হলে queued email পাঠানো হবে না।
- একসঙ্গে একাধিক processing run হলে script lock duplicate processing-এর ঝুঁকি কমায়।
- Recipient email format যাচাই করা হয়।
- `Automation_Log`-এ পাঠানো ও ব্যর্থতার ফলাফল লেখা হয়।

## বর্তমান সীমাবদ্ধতা
- এটি এখনো starter Gmail automation; পূর্ণ Progagent.AI Main Agent, Personal Agent, Progarash.Tech, Protech.Edu., model router, plugin manager বা three-task orchestration এখনো যুক্ত হয়নি।
- Admin identity authentication, role-based access control, encrypted credential vault এবং app-এর ভিতরে approval UI এখনো আলাদা করে বাস্তবায়ন ও পরীক্ষা করতে হবে।
- Android app-এর manual action এবং Apps Script hourly trigger আলাদা।
- Apps Script quotas ও Google account policies প্রযোজ্য।
