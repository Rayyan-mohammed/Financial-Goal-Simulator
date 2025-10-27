package com.example.financialgoalsimulator;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String PREFS_NAME = "FinancialGoalsPrefs";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getCurrentUser(Context context) {
        return getPrefs(context).getString("currentUser", null);
    }

    public static void setCurrentUser(Context context, String user) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString("currentUser", user);
        editor.apply();
    }

    // Added missing method that MainActivity was trying to call
    public static void clearCurrentUser(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.remove("currentUser");
        editor.apply();
    }
}

