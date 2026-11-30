/**
 * Progressive Gmail Automation backend.
 * Configure Script Properties:
 * API_KEY = a long random secret
 * SPREADSHEET_ID = your Google Sheet ID
 *
 * Sheet "Alerts" columns: To | Subject | Message | Status
 * Only rows whose Status is exactly APPROVED are eligible for sending.
 * Sheet "Automation_Log" columns: Timestamp | Source | To | Subject | Result
 */
function doPost(e) {
  try {
    const data = JSON.parse((e && e.postData && e.postData.contents) || "{}");
    const props = PropertiesService.getScriptProperties();
    const expected = props.getProperty("API_KEY");
    if (!expected || data.key !== expected) {
      return json_({ ok: false, error: "Unauthorized" });
    }

    const action = data.action || "status";
    if (action === "status") {
      return json_({
        ok: true,
        service: "Progressive Gmail Automation",
        status: "connected",
        approvalRequired: true
      });
    }

    // Calling this endpoint is an explicit manual action by the Admin.
    if (action === "testEmail") {
      const to = String(data.to || "").trim();
      if (!isValidEmail_(to)) {
        return json_({ ok: false, error: "Invalid recipient" });
      }
      MailApp.sendEmail({
        to: to,
        subject: String(data.subject || "Test email"),
        body: String(data.message || "")
      });
      log_("TEST", to, String(data.subject || ""), "SENT");
      return json_({ ok: true, message: "Test email sent" });
    }

    if (action === "processPending") return processPending_();
    return json_({ ok: false, error: "Unknown action" });
  } catch (err) {
    return json_({ ok: false, error: String(err && err.message ? err.message : err) });
  }
}

/**
 * Sends only rows explicitly marked APPROVED by the Admin in the Status column.
 * Blank/PENDING rows are never sent. A script lock prevents overlapping runs.
 */
function processPending_() {
  const lock = LockService.getScriptLock();
  if (!lock.tryLock(10000)) {
    return json_({ ok: false, error: "Another processing run is already active" });
  }

  try {
    const id = PropertiesService.getScriptProperties().getProperty("SPREADSHEET_ID");
    if (!id) throw new Error("Missing SPREADSHEET_ID script property");

    const ss = SpreadsheetApp.openById(id);
    const sheet = ss.getSheetByName("Alerts");
    if (!sheet) throw new Error('Create a sheet named "Alerts"');

    const values = sheet.getDataRange().getValues();
    if (values.length < 2) {
      return json_({ ok: true, processed: 0, sent: 0, failed: 0, skipped: 0, message: "No alert rows" });
    }

    let sent = 0;
    let failed = 0;
    let skipped = 0;

    for (let r = 1; r < values.length; r++) {
      const [toValue, subjectValue, bodyValue, statusValue] = values[r];
      const status = String(statusValue || "").trim().toUpperCase();

      // Approval is mandatory. Do not send blank, PENDING, or any other status.
      if (status !== "APPROVED") {
        skipped++;
        continue;
      }

      const to = String(toValue || "").trim();
      const subject = String(subjectValue || "Progressive Alert");
      const body = String(bodyValue || "");

      if (!isValidEmail_(to)) {
        const error = "ERROR: Invalid recipient";
        sheet.getRange(r + 1, 4).setValue(error);
        log_("SHEET", to, subject, error);
        failed++;
        continue;
      }

      try {
        MailApp.sendEmail({ to: to, subject: subject, body: body });
        // Mark sent only after MailApp completes successfully.
        sheet.getRange(r + 1, 4).setValue("SENT");
        log_("SHEET", to, subject, "SENT");
        sent++;
      } catch (err) {
        const error = "ERROR: " + String(err && err.message ? err.message : err);
        sheet.getRange(r + 1, 4).setValue(error);
        log_("SHEET", to, subject, error);
        failed++;
      }
    }

    return json_({
      ok: true,
      processed: sent + failed,
      sent: sent,
      failed: failed,
      skipped: skipped,
      approvalRequired: true
    });
  } finally {
    lock.releaseLock();
  }
}

function isValidEmail_(value) {
  return /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(String(value || "").trim());
}

function log_(source, to, subject, result) {
  const id = PropertiesService.getScriptProperties().getProperty("SPREADSHEET_ID");
  if (!id) return;

  const ss = SpreadsheetApp.openById(id);
  let sh = ss.getSheetByName("Automation_Log");
  if (!sh) {
    sh = ss.insertSheet("Automation_Log");
    sh.appendRow(["Timestamp", "Source", "To", "Subject", "Result"]);
  }
  sh.appendRow([new Date(), source, to, subject, result]);
}

function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

/** Run once manually in Apps Script editor to create the hourly trigger. */
function installHourlyTrigger() {
  ScriptApp.getProjectTriggers()
    .filter(t => t.getHandlerFunction() === "processPendingTrigger")
    .forEach(t => ScriptApp.deleteTrigger(t));
  ScriptApp.newTrigger("processPendingTrigger").timeBased().everyHours(1).create();
}

function processPendingTrigger() {
  processPending_();
}
