package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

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

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = Util.text(etEmail).toLowerCase(Locale.ROOT);
        String password = Util.text(etPassword);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter the email you registered with");
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Enter your password");
            return;
        }

        User user = db.login(email, Util.sha256(password));
        if (user == null) {
            tilPassword.setError("Email or password is incorrect");
            return;
        }

        new SessionManager(this).login(user.id);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
