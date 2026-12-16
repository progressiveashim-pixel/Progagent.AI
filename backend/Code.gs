/**
 * Progressive Gmail Automation backend.
 * Configure Script Properties:
 * AUTH_API_URL = your deployed PROGAGENT.AI Auth API base URL
 * SPREADSHEET_ID = your Google Sheet ID
 *
 * Sheet "Alerts" columns: To | Subject | Message | Status | Approval (must be APPROVED before sending)
 * Sheet "Automation_Log" columns: Timestamp | To | Subject | Result
 */
function doPost(e) {
  try {
    const data = JSON.parse((e && e.postData && e.postData.contents) || "{}");
    const auth = authorizeAdmin_(data.sessionToken);
    if (!auth.ok) return json_({ok:false, error:auth.error || "Admin authentication required"});
    const action = data.action || "status";
    if (action === "status") return json_({ok:true, service:"Progressive Gmail Automation", status:"connected"});
    if (action === "testEmail") {
      const to = String(data.to || "");
      if (!/^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(to)) return json_({ok:false,error:"Invalid recipient"});
      MailApp.sendEmail({to:to, subject:String(data.subject || "Test email"), body:String(data.message || "")});
      log_("TEST", to, String(data.subject || ""), "SENT");
      return json_({ok:true,message:"Test email sent"});
    }
    if (action === "processPending") return processPending_();
    return json_({ok:false,error:"Unknown action"});
  } catch (err) {
    return json_({ok:false,error:String(err)});
  }
}

function authorizeAdmin_(sessionToken) {
  const apiUrl = PropertiesService.getScriptProperties().getProperty("AUTH_API_URL");
  if (!apiUrl || !sessionToken) return {ok:false, error:"Missing Admin session or AUTH_API_URL"};
  try {
    const response = UrlFetchApp.fetch((apiUrl.endsWith("/") ? apiUrl.slice(0, -1) : apiUrl) + "/auth/introspect", {
      method: "post",
      contentType: "application/json",
      payload: JSON.stringify({token: String(sessionToken)}),
      muteHttpExceptions: true
    });
    if (response.getResponseCode() !== 200) return {ok:false, error:"Admin session is invalid or expired"};
    const result = JSON.parse(response.getContentText() || "{}");
    return result.ok === true && result.role === "ADMIN"
      ? {ok:true}
      : {ok:false, error:"Admin access required"};
  } catch (err) {
    return {ok:false, error:"Could not verify Admin session"};
  }
}

function processPending_() {
  const id = PropertiesService.getScriptProperties().getProperty("SPREADSHEET_ID");
  if (!id) throw new Error("Missing SPREADSHEET_ID script property");
  const ss = SpreadsheetApp.openById(id);
  const sheet = ss.getSheetByName("Alerts");
  if (!sheet) throw new Error('Create a sheet named "Alerts"');
  const values = sheet.getDataRange().getValues();
  if (values.length < 2) return json_({ok:true,processed:0,message:"No alert rows"});
  let sent = 0, failed = 0, skippedUnapproved = 0;
  for (let r = 1; r < values.length; r++) {
    const to = values[r][0];
    const subject = values[r][1];
    const body = values[r][2];
    const status = values[r][3];
    const approval = String(values[r][4] || "").trim().toUpperCase();

    // Fail closed: never send a scheduled row unless column E explicitly says APPROVED.
    if (!to || String(status).trim().toUpperCase() === "SENT") continue;
    if (approval !== "APPROVED") {
      skippedUnapproved++;
      continue;
    }

    try {
      MailApp.sendEmail({to:String(to), subject:String(subject || "Progressive Alert"), body:String(body || "")});
      sheet.getRange(r + 1, 4).setValue("SENT");
      log_("SHEET", String(to), String(subject || ""), "SENT");
      sent++;
    } catch (err) {
      sheet.getRange(r + 1, 4).setValue("ERROR: " + err.message);
      log_("SHEET", String(to), String(subject || ""), "ERROR: " + err.message);
      failed++;
    }
  }
  return json_({ok:true,sent:sent,failed:failed,skippedUnapproved:skippedUnapproved});
}

function log_(source, to, subject, result) {
  const id = PropertiesService.getScriptProperties().getProperty("SPREADSHEET_ID");
  if (!id) return;
  const ss = SpreadsheetApp.openById(id);
  let sh = ss.getSheetByName("Automation_Log");
  if (!sh) { sh = ss.insertSheet("Automation_Log"); sh.appendRow(["Timestamp","Source","To","Subject","Result"]); }
  sh.appendRow([new Date(), source, to, subject, result]);
}

function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}

/** Run once manually in Apps Script editor to create the hourly trigger. */
function installHourlyTrigger() {
  ScriptApp.getProjectTriggers().filter(t => t.getHandlerFunction() === "processPendingTrigger").forEach(t => ScriptApp.deleteTrigger(t));
  ScriptApp.newTrigger("processPendingTrigger").timeBased().everyHours(1).create();
}
function processPendingTrigger() { processPending_(); }
