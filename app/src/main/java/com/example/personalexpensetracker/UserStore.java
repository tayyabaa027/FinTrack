package com.example.personalexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

// Keeps every registered account.
// "FinTrackData" now holds only the logged-in user's name and email.
public class UserStore {

    private static String clean(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static SharedPreferences current(Context context) {
        return context.getSharedPreferences("FinTrackData", Context.MODE_PRIVATE);
    }

    private static SharedPreferences accounts(Context context) {
        SharedPreferences users = context.getSharedPreferences(
                "FinTrackUsers", Context.MODE_PRIVATE);

        // Copy the account saved by the old version
        String email = current(context).getString("email", null);
        String password = current(context).getString("password", null);
        if (email != null && password != null
                && !users.contains("password_" + clean(email))) {
            users.edit()
                    .putString("name_" + clean(email),
                            current(context).getString("name", "User"))
                    .putString("password_" + clean(email), password)
                    .apply();
        }
        return users;
    }

    public static boolean exists(Context context, String email) {
        return accounts(context).contains("password_" + clean(email));
    }

    public static void register(Context context, String name,
                                String email, String password) {
        accounts(context).edit()
                .putString("name_" + clean(email), name)
                .putString("password_" + clean(email), password)
                .apply();
    }

    public static boolean checkPassword(Context context,
                                        String email, String password) {
        return password.equals(accounts(context)
                .getString("password_" + clean(email), null));
    }

    public static void updatePassword(Context context,
                                      String email, String password) {
        accounts(context).edit()
                .putString("password_" + clean(email), password)
                .apply();

        // Remove the old copy so it cannot be used again
        current(context).edit().remove("password").apply();
    }

    public static void setLoggedIn(Context context, String email) {
        String name = accounts(context)
                .getString("name_" + clean(email), "User");
        current(context).edit()
                .putString("name", name)
                .putString("email", clean(email))
                .remove("password")
                .apply();
    }
}