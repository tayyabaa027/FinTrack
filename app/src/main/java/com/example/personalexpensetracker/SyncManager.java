package com.example.personalexpensetracker;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Syncs SQLite with the cloud in the background
public class SyncManager {

    public interface Callback {
        void onDone(String message);
    }

    // One thread, so two syncs never run at the same time
    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Set by the visible screen, to reload when cloud data arrives
    private static Runnable dataListener;

    public static void setDataListener(Runnable listener) {
        dataListener = listener;
    }

    // Silent sync, used after changes and when internet returns
    public static void sync(Context context) {
        sync(context, null);
    }

    public static void sync(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        String owner = ExpenseStorage.currentOwner(app);
        String baseUrl = app.getString(R.string.cloud_base_url).trim();

        EXECUTOR.execute(() -> {
            String message;
            int received = 0;

            if (!baseUrl.startsWith("https://")) {
                message = "Cloud sync is not set up (see cloud_base_url)";
            } else if (owner.isEmpty()) {
                message = "Log in to sync";
            } else {
                try {
                    CloudApi api = new CloudApi(baseUrl, owner);
                    SyncMerger changes = SyncMerger.merge(
                            ExpenseStorage.loadRecords(app, owner),
                            api.download());

                    for (SyncRecord record : changes.toSave) {
                        ExpenseStorage.saveFromCloud(app, owner, record);
                    }
                    if (!changes.toUpload.isEmpty()) {
                        api.upload(changes.toUpload);
                    }

                    received = changes.toSave.size();
                    message = "Synced: " + changes.toUpload.size()
                            + " sent, " + received + " received";
                    app.getSharedPreferences("FinTrackSync", Context.MODE_PRIVATE)
                            .edit()
                            .putLong("last_" + owner, System.currentTimeMillis())
                            .apply();
                } catch (Exception e) {
                    // Offline or server problem: data stays in SQLite
                    Log.w("FinTrackSync", "Sync failed", e);
                    message = "Could not sync. Your data is saved on this phone.";
                }
            }

            String result = message;
            boolean changed = received > 0;
            MAIN.post(() -> {
                if (changed && dataListener != null) {
                    dataListener.run();
                }
                if (callback != null) {
                    callback.onDone(result);
                }
            });
        });
    }
}