package com.example.personalexpensetracker;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

// Internal content provider: the only class that touches the database
public class TransactionProvider extends ContentProvider {

    // Must match android:authorities in AndroidManifest.xml
    public static final String AUTHORITY =
            "com.example.personalexpensetracker.provider";

    public static final Uri URI = Uri.parse(
            "content://" + AUTHORITY + "/" + FinTrackDbHelper.TABLE);

    private FinTrackDbHelper helper;

    @Override
    public boolean onCreate() {
        helper = new FinTrackDbHelper(getContext());
        return true;
    }

    private void checkUri(Uri uri) {
        if (!URI.equals(uri)) {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection,
                        @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        checkUri(uri);
        return helper.getReadableDatabase().query(FinTrackDbHelper.TABLE,
                projection, selection, selectionArgs, null, null, sortOrder);
    }

    // An existing row with the same owner and ID is left unchanged
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        checkUri(uri);
        helper.getWritableDatabase().insertWithOnConflict(
                FinTrackDbHelper.TABLE, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
        return uri;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        checkUri(uri);
        return helper.getWritableDatabase().update(
                FinTrackDbHelper.TABLE, values, selection, selectionArgs);
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        checkUri(uri);
        return helper.getWritableDatabase().delete(
                FinTrackDbHelper.TABLE, selection, selectionArgs);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".transactions";
    }
}