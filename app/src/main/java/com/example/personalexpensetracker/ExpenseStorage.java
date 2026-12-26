package com.example.personalexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class ExpenseStorage {

    private static final String PREF_NAME = "FinTrackExpenses";
    // Key used by the old version (not linked to any user)
    private static final String KEY_OLD = "expenses";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Each account gets its own key, based on the registered email
    private static String userKey(Context context) {
        String email = context
                .getSharedPreferences("FinTrackData", Context.MODE_PRIVATE)
                .getString("email", "");
        return "expenses_" + email.toLowerCase(Locale.ROOT);
    }

    // Newest transactions are first in the list
    public static ArrayList<Expense> loadExpenses(Context context) {

        SharedPreferences prefs = prefs(context);
        String key = userKey(context);
        String data = prefs.getString(key, null);
        boolean needsSave = false;

        // Move data saved by the old version to the current user, once
        if (data == null) {
            data = prefs.getString(KEY_OLD, null);
            needsSave = data != null;
        }

        ArrayList<Expense> list = new ArrayList<>();
        if (data == null) {
            return list;
        }

        try {
            JSONArray array = new JSONArray(data);

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);

                String id = object.optString("id", "");
                if (id.isEmpty()) {
                    id = UUID.randomUUID().toString();
                    needsSave = true;
                }

                list.add(new Expense(
                        id,
                        object.getString("title"),
                        object.getString("category"),
                        object.getDouble("amount"),
                        object.getString("date"),
                        object.optString("type", Expense.TYPE_EXPENSE)
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
            return list;
        }

        if (needsSave) {
            saveExpenses(context, list);
            prefs.edit().remove(KEY_OLD).apply();
        }

        return list;
    }

    public static void saveExpenses(Context context, ArrayList<Expense> list) {

        JSONArray array = new JSONArray();

        try {
            for (Expense expense : list) {
                JSONObject object = new JSONObject();
                object.put("id", expense.getId());
                object.put("title", expense.getTitle());
                object.put("category", expense.getCategory());
                object.put("amount", expense.getAmount());
                object.put("date", expense.getDate());
                object.put("type", expense.getType());
                array.put(object);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        prefs(context).edit()
                .putString(userKey(context), array.toString())
                .apply();
    }

    public static void addExpense(Context context, Expense expense) {
        ArrayList<Expense> list = loadExpenses(context);
        list.add(0, expense);
        saveExpenses(context, list);
    }

    public static void updateExpense(Context context, Expense updated) {
        ArrayList<Expense> list = loadExpenses(context);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                break;
            }
        }
        saveExpenses(context, list);
    }

    public static void deleteExpense(Context context, String id) {
        ArrayList<Expense> list = loadExpenses(context);
        list.removeIf(expense -> expense.getId().equals(id));
        saveExpenses(context, list);
    }
}