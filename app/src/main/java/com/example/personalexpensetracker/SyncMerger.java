package com.example.personalexpensetracker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Decides what to send and what to save. Rule: the latest change wins.
// Plain Java (no Android classes), so it is easy to test.
public class SyncMerger {

    public final List<SyncRecord> toUpload = new ArrayList<>();
    public final List<SyncRecord> toSave = new ArrayList<>();

    public static SyncMerger merge(Map<String, SyncRecord> local,
                                   Map<String, SyncRecord> remote) {
        SyncMerger result = new SyncMerger();

        for (SyncRecord mine : local.values()) {
            SyncRecord theirs = remote.get(mine.id);
            if (theirs == null || mine.updatedAt > theirs.updatedAt) {
                result.toUpload.add(mine);
            }
        }
        for (SyncRecord theirs : remote.values()) {
            SyncRecord mine = local.get(theirs.id);
            if (mine == null || theirs.updatedAt > mine.updatedAt) {
                result.toSave.add(theirs);
            }
        }
        return result;
    }
}