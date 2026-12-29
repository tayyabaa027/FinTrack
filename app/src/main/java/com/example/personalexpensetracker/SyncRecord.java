package com.example.personalexpensetracker;

// One transaction with the extra fields needed for syncing
public class SyncRecord {
    public String id;
    public String title;
    public String category;
    public double amount;
    public String date;
    public String type;
    public long createdAt;   // used for list order
    public long updatedAt;   // the newer copy wins
    public boolean deleted;  // deleted rows are kept, so other devices learn about it
}