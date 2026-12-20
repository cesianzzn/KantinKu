package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.SimpleSeekListener;
import com.example.kantinku.util.Util;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;
import com.example.kantinku.util.FirebaseSync;

/**
 * Registration form. Uses every required component:
 * text input, password input, Spinner, RadioButton, CheckBox, SeekBar and Button.
 */
public class RegisterActivity extends BaseActivity {

    private TextInputLayout tilName, tilNim, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etNim, etEmail, etPassword, etConfirm;
    private Spinner spFaculty;
    private TextView tvFacultyError, tvSpice;
    private RadioGroup rgRole;
    private SeekBar sbSpice;
    private CheckBox cbTerms;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        setupToolbar("Create account", true);

        db = new DatabaseHelper(this);
        tilName = findViewById(R.id.tilName);
        tilNim = findViewById(R.id.tilNim);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etNim = findViewById(R.id.etNim);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        spFaculty = findViewById(R.id.spFaculty);
        tvFacultyError = findViewById(R.id.tvFacultyError);
        tvSpice = findViewById(R.id.tvSpice);
        rgRole = findViewById(R.id.rgRole);
        sbSpice = findViewById(R.id.sbSpice);
        cbTerms = findViewById(R.id.cbTerms);

        // Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                getResources().getStringArray(R.array.study_programs));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFaculty.setAdapter(adapter);

        // SeekBar
        tvSpice.setText(Util.spiceLabel(sbSpice.getProgress()));
        sbSpice.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSpice.setText(Util.spiceLabel(progress));
            }
        });

        findViewById(R.id.btnRegister).setOnClickListener(v -> register());
    }

    private void register() {
        tilName.setError(null);
        tilNim.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = Util.text(etName);
        String nim = Util.text(etNim);
        String email = Util.text(etEmail).toLowerCase(Locale.ROOT);
        String password = Util.text(etPassword);
        String confirm = Util.text(etConfirm);

        boolean ok = true;

        if (name.length() < 3) {
            tilName.setError("Enter your full name (at least 3 letters)");
            ok = false;
        }
        if (!nim.matches("\\d{6,15}")) {
            tilNim.setError("Your ID should be 6 to 15 digits");
            ok = false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email, like name@campus.ac.id");
            ok = false;
        } else if (db.emailExists(email)) {
            tilEmail.setError("This email is already registered. Try logging in.");
            ok = false;
        }
        if (password.length() < 6) {
            tilPassword.setError("Use at least 6 characters");
            ok = false;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Passwords do not match");
            ok = false;
        }
        if (spFaculty.getSelectedItemPosition() == 0) {
            tvFacultyError.setVisibility(View.VISIBLE);
            ok = false;
        } else {
            tvFacultyError.setVisibility(View.GONE);
        }
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Tick the pickup box to continue", Toast.LENGTH_SHORT).show();
            ok = false;
        }
        if (!ok) return;

        RadioButton selectedRole = findViewById(rgRole.getCheckedRadioButtonId());
        String role = selectedRole != null ? selectedRole.getText().toString() : "Student";
        Object selectedFaculty = spFaculty.getSelectedItem();
        String faculty = selectedFaculty != null ? selectedFaculty.toString() : "";

        long id = db.insertUser(name, nim, email, Util.sha256(password),
                faculty, role, sbSpice.getProgress());
        if (id == -1) {
            Toast.makeText(this, "Could not create the account. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }
        FirebaseSync.uploadUser(id, name, nim, email, faculty, role, sbSpice.getProgress());

        Toast.makeText(this, "Account created. Log in to start ordering.", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_EMAIL, email);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
