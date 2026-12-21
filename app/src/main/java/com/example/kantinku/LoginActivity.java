package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;


import com.example.kantinku.util.Auth;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.kantinku.util.LoginLimiter;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.User;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.Util;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    /** Intent extra: email to pre-fill (sent by RegisterActivity). */
    public static final String EXTRA_EMAIL = "extra_email";

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private DatabaseHelper db;
    private LoginLimiter limiter;
    private TextView btnLogin;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        String prefill = getIntent().getStringExtra(EXTRA_EMAIL);
        if (prefill != null) {
            etEmail.setText(prefill);
            etPassword.requestFocus();
        }

        limiter = new LoginLimiter(this);
        btnLogin = findViewById(R.id.btnLogin);
        etEmail.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) { showLock(); }
        });
        showLock();
        findViewById(R.id.tvForgot).setOnClickListener(v -> forgotPassword());

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = Util.text(etEmail).toLowerCase(Locale.ROOT);
        String password = Util.text(etPassword);

        if (!Auth.isUniversityEmail(email)) {
            tilEmail.setError("Use your President University email");
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Enter your password");
            return;
        }

        if (limiter.remainingMs(email) > 0) {
            showLock();
            return;
        }

        btnLogin.setEnabled(false);
        tilEmail.setError(null);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signInWithEmailAndPassword(email, password)
                .addOnFailureListener(e -> {
                    showLock();
                    // Only wrong credentials count; network errors do not.
                    if (e instanceof FirebaseAuthInvalidCredentialsException
                            || e instanceof FirebaseAuthInvalidUserException) {
                        int left = limiter.fail(email);
                        tilPassword.setError(left > 0
                                ? "Email or password is incorrect. Attempts left: " + left
                                : "Too many attempts. Wait 5 minutes.");
                        showLock();
                    } else {
                        tilPassword.setError(e.getLocalizedMessage());
                    }
                })
                .addOnSuccessListener(result -> {
                    limiter.reset(email);
                    User local = db.findByEmail(email);
                    if (local != null) {
                        open(local);
                        return;
                    }
                    // New phone: copy the profile from Firestore.
                    FirebaseFirestore.getInstance().collection("users").document(email).get()
                            .addOnSuccessListener(d -> {
                                if (!d.exists()) {
                                    fail("Profile not found. Register on your first phone again.");
                                    return;
                                }
                                Long spice = d.getLong("spicePref");
                                open(db.upsertUser(d.getString("name"), d.getString("studentId"), email,
                                        d.getString("faculty"), d.getString("role"),
                                        spice == null ? 2 : spice.intValue()));
                            })
                            .addOnFailureListener(e -> fail("Could not load your profile. Try again."));
                });
    }

    private void open(User user) {
        new SessionManager(this).login(user.id);
        Intent intent = Auth.home(this, user);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void fail(String message) {
        FirebaseAuth.getInstance().signOut();
        tilPassword.setError(message);
        showLock();
    }

    /** Disables the button with a countdown while the typed email is locked. */
    private void showLock() {
        if (timer != null) timer.cancel();
        String email = Util.text(etEmail).toLowerCase(Locale.ROOT);
        long left = limiter.remainingMs(email);
        btnLogin.setEnabled(left == 0);
        btnLogin.setText("Log in");
        if (left == 0) return;
        timer = new CountDownTimer(left, 1000) {
            public void onTick(long ms) {
                long sec = (ms + 999) / 1000;
                btnLogin.setText(String.format(Locale.US, "Try again in %d:%02d", sec / 60, sec % 60));
            }
            public void onFinish() {
                tilPassword.setError(null);
                showLock();
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }

    /** Firebase emails a reset link, so only the owner of the inbox can change the password. */
    private void forgotPassword() {
        String email = Util.text(etEmail).toLowerCase(Locale.ROOT);
        if (!Auth.isUniversityEmail(email)) {
            tilEmail.setError("Type your President University email first");
            return;
        }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> Toast.makeText(this,
                        "If that account exists, a reset link is on its way.", Toast.LENGTH_LONG).show())
                .addOnFailureListener(e -> tilEmail.setError(e.getLocalizedMessage()));
    }
}
