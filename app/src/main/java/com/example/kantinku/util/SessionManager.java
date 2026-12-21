package com.example.kantinku.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;

/** Remembers which user is logged in (SharedPreferences). */
public class SessionManager {
    private static final String PREF = "kantinku_session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void login(int userId) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public boolean isLoggedIn() {
        return getUserId() != -1 && FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    public void logout() {
        prefs.edit().remove(KEY_USER_ID).apply();
        CartManager.clear();
        FirebaseAuth.getInstance().signOut();
    }
}
