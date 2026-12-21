package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.util.Auth;
import com.example.kantinku.util.SessionManager;

/** Launcher screen: waits briefly, then opens Main (logged in) or Login. */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            boolean loggedIn = new SessionManager(this).isLoggedIn();
            Intent intent = new Intent(this, LoginActivity.class);
            if (loggedIn) {
                intent = Auth.home(this, new DatabaseHelper(this).getUser(new SessionManager(this).getUserId()));
            }
            startActivity(intent);
            finish();
        }, 1500);
    }
}
