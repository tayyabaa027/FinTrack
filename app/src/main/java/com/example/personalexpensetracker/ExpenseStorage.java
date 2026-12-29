package com.example.personalexpensetracker;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static com.example.personalexpensetracker.FinTrackDbHelper.*;

// Offline-first storage: every change is saved in SQLite first
// (through TransactionProvider) and synced to the cloud afterwards
public class ExpenseStorage {

    private static final String PREF_NAME = "FinTrackExpenses";
    // Key used by the oldest version (not linked to any user)
    private static final String KEY_OLD = "expenses";

    private static final String BY_ID = COL_OWNER + "=? AND " + COL_ID + "=?";

    // Email of the logged-in user
    public static String currentOwner(Context context) {
        return context
                .getSharedPreferences("FinTrackData", Context.MODE_PRIVATE)
                .getString("email", "")
                .toLowerCase(Locale.ROOT);
    }

    // Newest transactions are first in the list
    public static ArrayList<Expense> loadExpenses(Context context) {
        String owner = currentOwner(context);
        ArrayList<Expense> list = new ArrayList<>();

        for (SyncRecord r : loadRecords(context, owner).values()) {
            if (!r.deleted) {
                list.add(new Expense(r.id, r.title, r.category,
                        r.amount, r.date, r.type));
            }
        }
        return list;
    }

    public static void addExpense(Context context, Expense expense) {
        String owner = currentOwner(context);
        moveOldData(context, owner);

        long now = System.currentTimeMillis();
        SyncRecord record = toRecord(expense);
        record.createdAt = now;
        record.updatedAt = now;
        context.getContentResolver()
                .insert(TransactionProvider.URI, values(owner, record));

        SyncManager.sync(context);
    }

    public static void updateExpense(Context context, Expense expense) {
        String owner = currentOwner(context);
        SyncRecord old = loadRecords(context, owner).get(expense.getId());
        if (old == null) {
            return;
        }

        SyncRecord record = toRecord(expense);
        record.createdAt = old.createdAt;
        record.updatedAt = newerThan(old.updatedAt);
        context.getContentResolver().update(TransactionProvider.URI,
                values(owner, record), BY_ID,
                new String[]{owner, record.id});

        SyncManager.sync(context);
    }

    public static void deleteExpense(Context context, String id) {
        String owner = currentOwner(context);
        SyncRecord old = loadRecords(context, owner).get(id);
        if (old == null) {
            return;
        }
        markDeleted(context, owner, old);
        SyncManager.sync(context);
    }

    public static void deleteAll(Context context) {
        String owner = currentOwner(context);
        for (SyncRecord record : loadRecords(context, owner).values()) {
            if (!record.deleted) {
                markDeleted(context, owner, record);
            }
        }
        SyncManager.sync(context);
    }

    // Every row of one user, including deleted ones (needed for syncing)
    static Map<String, SyncRecord> loadRecords(Context context, String owner) {
        moveOldData(context, owner);
        Map<String, SyncRecord> records = new LinkedHashMap<>();

        try (Cursor c = context.getContentResolver().query(
                TransactionProvider.URI, null, COL_OWNER + "=?",
                new String[]{owner}, COL_CREATED + " DESC")) {

            while (c != null && c.moveToNext()) {
                SyncRecord r = new SyncRecord();
                r.id = c.getString(c.getColumnIndexOrThrow(COL_ID));
                r.title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
                r.category = c.getString(c.getColumnIndexOrThrow(COL_CATEGORY));
                r.amount = c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT));
                r.date = c.getString(c.getColumnIndexOrThrow(COL_DATE));
                r.type = c.getString(c.getColumnIndexOrThrow(COL_TYPE));
                r.createdAt = c.getLong(c.getColumnIndexOrThrow(COL_CREATED));
                r.updatedAt = c.getLong(c.getColumnIndexOrThrow(COL_UPDATED));
                r.deleted = c.getInt(c.getColumnIndexOrThrow(COL_DELETED)) == 1;
                records.put(r.id, r);
            }
        }
        return records;
    }

    // Saves a row received from the cloud, unless the local one is newer
    static void saveFromCloud(Context context, String owner, SyncRecord record) {
        ContentResolver resolver = context.getContentResolver();
        int changed = resolver.update(TransactionProvider.URI,
                values(owner, record),
                BY_ID + " AND " + COL_UPDATED + "<?",
                new String[]{owner, record.id,
                        String.valueOf(record.updatedAt)});
        if (changed == 0) {
            // Ignored by the provider if the row already exists
            resolver.insert(TransactionProvider.URI, values(owner, record));
        }
    }

    private static void markDeleted(Context context, String owner,
                                    SyncRecord record) {
        record.deleted = true;
        record.updatedAt = newerThan(record.updatedAt);
        context.getContentResolver().update(TransactionProvider.URI,
                values(owner, record), BY_ID,
                new String[]{owner, record.id});
    }

    // Still works if this phone's clock is behind the other device
    private static long newerThan(long previous) {
        return Math.max(System.currentTimeMillis(), previous + 1);
    }

    private static SyncRecord toRecord(Expense expense) {
        SyncRecord r = new SyncRecord();
        r.id = expense.getId();
        r.title = expense.getTitle();
        r.category = expense.getCategory();
        r.amount = expense.getAmount();
        r.date = expense.getDate();
        r.type = expense.getType();
        return r;
    }

    private static ContentValues values(String owner, SyncRecord r) {
        ContentValues v = new ContentValues();
        v.put(COL_ID, r.id);
        v.put(COL_OWNER, owner);
        v.put(COL_TITLE, r.title);
        v.put(COL_CATEGORY, r.category);
        v.put(COL_AMOUNT, r.amount);
        v.put(COL_DATE, r.date);
        v.put(COL_TYPE, r.type);
        v.put(COL_CREATED, r.createdAt);
        v.put(COL_UPDATED, r.updatedAt);
        v.put(COL_DELETED, r.deleted ? 1 : 0);
        return v;
    }

    // Copies transactions saved by the SharedPreferences version, once per user.
    // The old data is not erased, so it stays as a backup.
    private static synchronized void moveOldData(Context context, String owner) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String doneKey = "moved_" + owner;
        if (owner.isEmpty() || prefs.getBoolean(doneKey, false)) {
            return;
        }

        String data = prefs.getString("expenses_" + owner, null);
        boolean oldest = data == null;
        if (oldest) {
            data = prefs.getString(KEY_OLD, null);
        }

        if (data != null) {
            try {
                JSONArray array = new JSONArray(data);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);

                    SyncRecord r = new SyncRecord();
                    r.id = o.optString("id", "");
                    if (r.id.isEmpty()) {
                        r.id = UUID.randomUUID().toString();
                    }
                    r.title = o.getString("title");
                    r.category = o.getString("category");
                    r.amount = o.getDouble("amount");
                    r.date = o.getString("date");
                    r.type = o.optString("type", Expense.TYPE_EXPENSE);
                    r.createdAt = array.length() - i; // keeps the old order
                    r.updatedAt = 1;                  // any later edit wins

                    context.getContentResolver()
                            .insert(TransactionProvider.URI, values(owner, r));
                }
            } catch (JSONException e) {
                e.printStackTrace();
                return; // try again next time
            }
        }

        SharedPreferences.Editor editor = prefs.edit().putBoolean(doneKey, true);
        if (oldest) {
            editor.remove(KEY_OLD);
        }
        editor.apply();
    }
}