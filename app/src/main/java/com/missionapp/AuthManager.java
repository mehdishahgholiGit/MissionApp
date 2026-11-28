package com.missionapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * Email verification for this device. The app only talks to one HTTPS endpoint (see assets/auth_config.json);
 * the personnel list and the email sending live on that server, never inside the app.
 * If no endpoint is configured the gate is off and the app works as before.
 */
final class AuthManager {
    private AuthManager() {}

    interface Callback { void done(JSONObject res, String netError); }

    private static String cachedEndpoint;

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("auth", 0); }

    static String endpoint(Context c) {
        if (cachedEndpoint != null) return cachedEndpoint;
        String e = "";
        try (InputStream is = c.getAssets().open("auth_config.json"); ByteArrayOutputStream bo = new ByteArrayOutputStream()) {
            byte[] b = new byte[2048]; int n;
            while ((n = is.read(b)) > 0) bo.write(b, 0, n);
            e = new JSONObject(new String(bo.toByteArray(), StandardCharsets.UTF_8)).optString("endpoint", "").trim();
        } catch (Exception ignored) {}
        if (!e.startsWith("https://")) e = "";   // only HTTPS endpoints are accepted
        cachedEndpoint = e;
        return e;
    }

    static boolean enabled(Context c) { return !endpoint(c).isEmpty(); }
    static boolean isVerified(Context c) { return !prefs(c).getString("token", "").isEmpty(); }
    static boolean required(Context c) { return enabled(c) && !isVerified(c); }
    static String name(Context c) { return prefs(c).getString("name", ""); }
    static String email(Context c) { return prefs(c).getString("email", ""); }

    static String deviceId(Context c) {
        SharedPreferences p = prefs(c);
        String id = p.getString("deviceId", "");
        if (id.isEmpty()) { id = UUID.randomUUID().toString(); p.edit().putString("deviceId", id).apply(); }
        return id;
    }

    static void save(Context c, String email, String name, String token) {
        prefs(c).edit().putString("email", email).putString("name", name).putString("token", token).putLong("verifiedAt", System.currentTimeMillis()).apply();
    }

    static void clear(Context c) { prefs(c).edit().remove("token").remove("name").remove("email").remove("verifiedAt").apply(); }

    static String normEmail(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ROOT); }

    static void request(Context c, String email, Callback cb) {
        try {
            JSONObject b = new JSONObject().put("action", "request").put("email", normEmail(email)).put("deviceId", deviceId(c));
            call(c, b, cb);
        } catch (Exception e) { cb.done(null, "error"); }
    }

    static void verify(Context c, String email, String code, Callback cb) {
        try {
            JSONObject b = new JSONObject().put("action", "verify").put("email", normEmail(email)).put("code", code.trim()).put("deviceId", deviceId(c));
            call(c, b, cb);
        } catch (Exception e) { cb.done(null, "error"); }
    }

    /** Best-effort re-check (e.g. employee removed from the list). Network failures are reported as netError and must be ignored. */
    static void check(Context c, Callback cb) {
        try {
            JSONObject b = new JSONObject().put("action", "check").put("email", email(c)).put("token", prefs(c).getString("token", "")).put("deviceId", deviceId(c));
            call(c, b, cb);
        } catch (Exception e) { cb.done(null, "error"); }
    }

    private static void call(final Context c, final JSONObject body, final Callback cb) {
        final String url = endpoint(c);
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            JSONObject res = null;
            String net = null;
            HttpURLConnection con = null;
            try {
                con = (HttpURLConnection) new URL(url).openConnection();
                con.setRequestMethod("POST");
                con.setConnectTimeout(15000);
                con.setReadTimeout(25000);
                con.setDoOutput(true);
                con.setInstanceFollowRedirects(true);
                con.setRequestProperty("Content-Type", "text/plain; charset=UTF-8");
                byte[] data = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = con.getOutputStream()) { os.write(data); }
                int code = con.getResponseCode();
                InputStream is = code >= 400 ? con.getErrorStream() : con.getInputStream();
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                if (is != null) { byte[] b = new byte[4096]; int n; while ((n = is.read(b)) > 0) bo.write(b, 0, n); is.close(); }
                String txt = new String(bo.toByteArray(), StandardCharsets.UTF_8).trim();
                if (txt.startsWith("{")) res = new JSONObject(txt); else net = "bad_response";
            } catch (Exception e) {
                net = "network";
            } finally {
                if (con != null) con.disconnect();
            }
            final JSONObject r = res; final String n = net;
            main.post(() -> cb.done(r, n));
        }).start();
    }
}
