# Progressive Gmail Automation — Android project + Google Apps Script

এই প্যাকেজে Android Studio project এবং Google Apps Script backend আছে। এটি এখনো compiled APK নয়; Android SDK/Gradle দিয়ে build করতে হবে এবং Google backend আপনার অ্যাকাউন্টে deploy করতে হবে।

## Google Sheet
দুটি tab রাখুন:
- Alerts: To | Subject | Message | Status
- Automation_Log: backend নিজে তৈরি করবে।

## Apps Script backend
1. Google Sheet → Extensions → Apps Script.
2. backend/Code.gs-এর কোড paste করুন।
3. Script Properties-এ API_KEY (নিজের random secret) এবং SPREADSHEET_ID যোগ করুন।
4. Deploy → New deployment → Web app; Execute as Me; access Anyone (API key enforced).
5. /exec URL কপি করুন এবং MailApp permission authorize করুন।

Web app URL ও API key গোপন রাখুন। APK-তে রাখা key নিরাপদ secret vault নয়।

## Android APK build
Android Studio-তে project open, Gradle sync, তারপর Build → Build APK(s).
APK path: app/build/outputs/apk/debug/app-debug.apk

## Limitations
Plain-text email only. Android manual actions ও hourly Apps Script trigger আলাদা। Apps Script quotas apply. এটি production OAuth multi-user service নয়.
