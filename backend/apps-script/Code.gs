/**
 * MissionApp - email verification backend (Google Apps Script web app)
 *
 * The app sends three kinds of requests (POST, JSON body):
 *   {action:"request", email, deviceId}        -> emails a 6-digit code to a person on the Personnel sheet
 *   {action:"verify",  email, code, deviceId}  -> checks the code, returns {ok, name, token}
 *   {action:"check",   email, token, deviceId} -> tells whether the device is still allowed
 *
 * Personnel list: a sheet tab named "Personnel" with the header row  Email | FullName | Active
 * (Active: 1 = allowed, 0 = removed). The list never leaves this script; the app only receives the name
 * of the person who proved ownership of an email address.
 */
var SHEET_NAME = 'Personnel';
var CODE_TTL = 600;               // seconds a code stays valid
var MAX_ATTEMPTS = 5;             // wrong codes allowed per code
var MAX_REQUESTS_PER_HOUR = 5;    // codes per email per hour
var APP_NAME = 'سامانهٔ مأموریت';

function doGet() {
  return ContentService.createTextOutput('MissionApp auth is running');
}

function doPost(e) {
  var out;
  try {
    var body = JSON.parse(e.postData.contents);
    var email = normEmail_(body.email);
    switch (body.action) {
      case 'request': out = requestCode_(email); break;
      case 'verify': out = verifyCode_(email, String(body.code || '').trim(), String(body.deviceId || '')); break;
      case 'check': out = checkToken_(email, String(body.token || ''), String(body.deviceId || '')); break;
      default: out = { ok: false, error: 'bad_request' };
    }
  } catch (err) {
    out = { ok: false, error: 'server_error' };
  }
  return ContentService.createTextOutput(JSON.stringify(out)).setMimeType(ContentService.MimeType.JSON);
}

// ---------------------------------------------------------------- actions

function requestCode_(email) {
  var p = people_()[email];
  if (!p) return { ok: false, error: 'not_found' };
  if (!p.active) return { ok: false, error: 'inactive' };

  var cache = CacheService.getScriptCache();
  var rk = 'r:' + email;
  var n = Number(cache.get(rk) || 0);
  if (n >= MAX_REQUESTS_PER_HOUR) return { ok: false, error: 'rate_limited' };
  cache.put(rk, String(n + 1), 3600);

  var code = newCode_();
  cache.put('c:' + email, hash_(code + ':' + email), CODE_TTL);
  cache.remove('a:' + email);

  var html =
    '<div dir="rtl" style="font-family:Tahoma,Arial,sans-serif;font-size:15px;line-height:2;text-align:right">' +
    '<p>سلام ' + esc_(p.name) + '،</p>' +
    '<p>کد تأیید شما برای ورود به برنامهٔ مدیریت مأموریت:</p>' +
    '<p style="font-size:32px;font-weight:bold;letter-spacing:8px;direction:ltr;text-align:center;margin:14px 0">' + code + '</p>' +
    '<p>این کد ' + Math.round(CODE_TTL / 60) + ' دقیقه معتبر است و فقط یک‌بار قابل استفاده است. این کد را به هیچ‌کس ندهید.</p>' +
    '<p style="color:#666">اگر شما درخواست ورود نداده‌اید، این ایمیل را نادیده بگیرید.</p></div>';
  var text = 'کد تأیید برنامهٔ مدیریت مأموریت: ' + code + '\nاین کد ' + Math.round(CODE_TTL / 60) + ' دقیقه معتبر است.';
  try {
    MailApp.sendEmail({ to: email, subject: 'کد تأیید ورود: ' + code, body: text, htmlBody: html, name: APP_NAME });
  } catch (err) {
    cache.remove('c:' + email);
    return { ok: false, error: 'mail_failed' };
  }
  return { ok: true, ttl: CODE_TTL };
}

function verifyCode_(email, code, deviceId) {
  var p = people_()[email];
  if (!p || !p.active) return { ok: false, error: 'not_found' };
  var cache = CacheService.getScriptCache();
  var stored = cache.get('c:' + email);
  if (!stored) return { ok: false, error: 'expired' };

  var ak = 'a:' + email;
  var attempts = Number(cache.get(ak) || 0);
  if (attempts >= MAX_ATTEMPTS) { cache.remove('c:' + email); return { ok: false, error: 'too_many' }; }

  if (hash_(code + ':' + email) !== stored) {
    attempts++;
    cache.put(ak, String(attempts), CODE_TTL);
    var left = MAX_ATTEMPTS - attempts;
    if (left <= 0) { cache.remove('c:' + email); return { ok: false, error: 'too_many' }; }
    return { ok: false, error: 'bad_code', left: left };
  }
  cache.remove('c:' + email);
  cache.remove(ak);
  return { ok: true, name: p.name, token: token_(email, deviceId) };
}

function checkToken_(email, token, deviceId) {
  var p = people_()[email];
  if (!p || !p.active) return { ok: false, error: 'revoked' };
  if (token !== token_(email, deviceId)) return { ok: false, error: 'revoked' };
  return { ok: true, name: p.name };
}

// ---------------------------------------------------------------- helpers

function people_() {
  var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(SHEET_NAME);
  var rows = sh.getDataRange().getValues();
  var map = {};
  for (var i = 1; i < rows.length; i++) {
    var em = normEmail_(rows[i][0]);
    if (!em) continue;
    var a = String(rows[i][2]).trim().toLowerCase();
    map[em] = { name: String(rows[i][1] || '').trim(), active: !(a === '0' || a === 'false' || a === 'no') };
  }
  return map;
}

function normEmail_(s) { return String(s || '').trim().toLowerCase(); }
function esc_(s) { return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }

function secret_() {
  var props = PropertiesService.getScriptProperties();
  var s = props.getProperty('SECRET');
  if (!s) { s = Utilities.getUuid() + Utilities.getUuid(); props.setProperty('SECRET', s); }
  return s;
}

function newCode_() {
  var n = parseInt(Utilities.getUuid().replace(/-/g, '').substr(0, 8), 16) % 900000 + 100000;
  return String(n);
}

function hash_(s) {
  var d = Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, s + '|' + secret_());
  return d.map(function (b) { return ('0' + (b & 0xff).toString(16)).slice(-2); }).join('');
}

function token_(email, deviceId) {
  return Utilities.base64EncodeWebSafe(Utilities.computeHmacSha256Signature(email + '|' + deviceId, secret_()));
}

/** Run once from the editor to grant the mail/sheet permissions before deploying. */
function authorize() {
  MailApp.getRemainingDailyQuota();
  SpreadsheetApp.getActiveSpreadsheet().getName();
}
