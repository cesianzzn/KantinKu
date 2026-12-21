package com.example.kantinku.util;

import android.content.Context;
import android.content.SharedPreferences;

/** 3 wrong attempts lock that email for 5 minutes. Survives app restarts. */
public class LoginLimiter {
    private static final int MAX = 3;
    private static final long LOCK_MS = 5 * 60 * 1000L;
    private final SharedPreferences prefs;

    public LoginLimiter(Context c) {
        prefs = c.getSharedPreferences("login_limit", Context.MODE_PRIVATE);
    }

    public long remainingMs(String key) {
        long left = prefs.getLong("until_" + key, 0) - System.currentTimeMillis();
        return Math.max(0, Math.min(left, LOCK_MS));
    }

    /** Records a failure and returns attempts left (0 = now locked). */
    public int fail(String key) {
        int n = prefs.getInt("count_" + key, 0) + 1;
        if (n >= MAX) {
            prefs.edit().remove("count_" + key)
                    .putLong("until_" + key, System.currentTimeMillis() + LOCK_MS).apply();
            return 0;
        }
        prefs.edit().putInt("count_" + key, n).apply();
        return MAX - n;
    }

    public void reset(String key) {
        prefs.edit().remove("count_" + key).remove("until_" + key).apply();
    }
}
