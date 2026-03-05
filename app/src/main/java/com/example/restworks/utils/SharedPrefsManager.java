package com.example.restworks.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsManager {
    private static SharedPrefsManager instance;
    private SharedPreferences sharedPreferences;

    private SharedPrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(
                Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefsManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUser(int userId, String userName, String role) {
        sharedPreferences.edit()
                .putInt(Constants.PREF_USER_ID, userId)
                .putString(Constants.PREF_USER_NAME, userName)
                .putString(Constants.PREF_USER_ROLE, role)
                .apply();
    }

    public void clearUser() {
        sharedPreferences.edit()
                .remove(Constants.PREF_USER_ID)
                .remove(Constants.PREF_USER_NAME)
                .remove(Constants.PREF_USER_ROLE)
                .apply();
    }

    public int getUserId() {
        return sharedPreferences.getInt(Constants.PREF_USER_ID, -1);
    }

    public String getUserName() {
        return sharedPreferences.getString(Constants.PREF_USER_NAME, null);
    }

    public String getUserRole() {
        return sharedPreferences.getString(Constants.PREF_USER_ROLE, null);
    }

    public boolean isLoggedIn() {
        return getUserId() != -1;
    }
}