package com.example.personalexpensetracker;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// SQLite database that stores transactions on the device
public class FinTrackDbHelper extends SQLiteOpenHelper {

    public static final String TABLE = "transactions";
    public static final String COL_ID = "id";
    public static final String COL_OWNER = "owner";
    public static final String COL_TITLE = "title";
    public static final String COL_CATEGORY = "category";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_DATE = "date";
    public static final String COL_TYPE = "type";
    public static final String COL_CREATED = "created_at";
    public static final String COL_UPDATED = "updated_at";
    public static final String COL_DELETED = "deleted";

    public FinTrackDbHelper(Context context) {
        super(context, "fintrack.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " TEXT NOT NULL, "
                + COL_OWNER + " TEXT NOT NULL, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_AMOUNT + " REAL NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_CREATED + " INTEGER NOT NULL, "
                + COL_UPDATED + " INTEGER NOT NULL, "
                + COL_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + "PRIMARY KEY (" + COL_OWNER + ", " + COL_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first version, so there is nothing to upgrade yet
    }
}