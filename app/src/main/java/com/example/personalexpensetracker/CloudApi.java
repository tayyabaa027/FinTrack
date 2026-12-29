package com.example.personalexpensetracker;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Web service calls to the Firebase Realtime Database REST API.
// Run these on a background thread only.
public class CloudApi {

    private final String transactionsUrl;

    public CloudApi(String baseUrl, String email)
            throws NoSuchAlgorithmException {
        transactionsUrl = baseUrl.replaceAll("/+$", "")
                + "/users/" + userKey(email) + "/transactions.json";
    }

    // SHA-256 of the email, so the address itself is not in the URL
    static String userKey(String email) throws NoSuchAlgorithmException {
        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(email.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        }
        return hex.toString();
    }

    // GET all transactions of this user
    public Map<String, SyncRecord> download()
            throws IOException, JSONException {
        String body = request("GET", null);
        Map<String, SyncRecord> records = new HashMap<>();
        if (body.trim().equals("null")) {
            return records; // nothing uploaded yet
        }

        JSONObject all = new JSONObject(body);
        Iterator<String> ids = all.keys();
        while (ids.hasNext()) {
            String id = ids.next();
            SyncRecord record = fromJson(id, all.optJSONObject(id));
            if (record != null) {
                records.put(id, record);
            }
        }
        return records;
    }

    // PATCH: adds or replaces only the transactions that are sent
    public void upload(List<SyncRecord> records)
            throws IOException, JSONException {
        JSONObject body = new JSONObject();
        for (SyncRecord r : records) {
            JSONObject o = new JSONObject();
            o.put("title", r.title);
            o.put("category", r.category);
            o.put("amount", r.amount);
            o.put("date", r.date);
            o.put("type", r.type);
            o.put("createdAt", r.createdAt);
            o.put("updatedAt", r.updatedAt);
            o.put("deleted", r.deleted);
            body.put(r.id, o);
        }
        request("PATCH", body.toString());
    }

    // Returns null for incomplete data (for example a wrong Postman request)
    private static SyncRecord fromJson(String id, JSONObject o) {
        if (o == null) {
            return null;
        }
        SyncRecord r = new SyncRecord();
        r.id = id;
        r.title = o.optString("title", "");
        r.category = o.optString("category", "Other");
        r.amount = o.optDouble("amount", 0);
        r.type = o.optString("type", Expense.TYPE_EXPENSE);
        r.updatedAt = o.optLong("updatedAt", 0);
        r.createdAt = o.optLong("createdAt", r.updatedAt);
        r.deleted = o.optBoolean("deleted", false);
        r.date = o.optString("date", "");
        if (r.date.isEmpty()) {
            r.date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(new Date(r.createdAt));
        }

        boolean valid = !r.title.isEmpty() && r.updatedAt > 0
                && r.amount > 0 && !Double.isInfinite(r.amount);
        return valid ? r : null;
    }

    private String request(String method, String body) throws IOException {
        HttpURLConnection connection =
                (HttpURLConnection) new URL(transactionsUrl).openConnection();
        try {
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("Accept", "application/json");

            if (body == null) {
                connection.setRequestMethod(method);
            } else {
                // Firebase reads this header, so PATCH works on every device
                connection.setRequestMethod("POST");
                connection.setRequestProperty("X-HTTP-Method-Override", method);
                connection.setRequestProperty("Content-Type",
                        "application/json; charset=utf-8");
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }

            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("Server error " + code);
            }

            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream result = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int length;
                while ((length = in.read(buffer)) != -1) {
                    result.write(buffer, 0, length);
                }
                return result.toString("UTF-8");
            }
        } finally {
            connection.disconnect();
        }
    }
}