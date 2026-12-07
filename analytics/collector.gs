/**
 * Nimo analytics collector - Google Apps Script Web App
 * ------------------------------------------------------------------
 * The app POSTs anonymous JSON batches:
 *   { install_id, version, device, android, events: [ { name, ts, props } ] }
 *
 * Setup (5 minutes, free):
 * 1. Create a Google Sheet. Add this header row:
 *    received_at | install_id | version | device | android | event | event_ts | props
 * 2. Copy the Sheet ID from its URL (between /d/ and /edit) into SHEET_ID below.
 * 3. Go to https://script.google.com > New project, paste this whole file.
 * 4. Deploy > New deployment > type "Web app",
 *    Execute as: Me, Who has access: Anyone.
 * 5. Copy the deployment URL and paste it into Analytics.kt:
 *    private const val ENDPOINT = "https://script.google.com/macros/s/.../exec"
 *
 * Note: keep the URL private-ish; anyone with it can append rows.
 */
const SHEET_ID = 'YOUR_SHEET_ID';

function doPost(e) {
  try {
    const body = JSON.parse(e.postData.contents);
    const sheet = SpreadsheetApp.openById(SHEET_ID).getSheets()[0];
    const received = new Date();
    (body.events || []).forEach(function (ev) {
      sheet.appendRow([
        received,
        body.install_id || '',
        body.version || '',
        body.device || '',
        body.android || '',
        ev.name || '',
        ev.ts ? new Date(ev.ts) : '',
        JSON.stringify(ev.props || {})
      ]);
    });
    return ContentService
      .createTextOutput(JSON.stringify({ ok: true }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ ok: false, error: String(err) }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}

/** Optional: quick browser check that the deployment is live. */
function doGet() {
  return ContentService
    .createTextOutput(JSON.stringify({ ok: true, service: 'nimo-analytics' }))
    .setMimeType(ContentService.MimeType.JSON);
}
