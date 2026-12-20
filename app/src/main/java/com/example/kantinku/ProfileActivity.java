package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.User;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.SimpleSeekListener;
import com.example.kantinku.util.Util;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends BaseActivity {

    private DatabaseHelper db;
    private SessionManager session;
    private User user;

    private TextInputLayout tilName;
    private TextInputEditText etName;
    private Spinner spFaculty;
    private SeekBar sbSpice;
    private TextView tvSpice, tvAvatar, tvHeaderName, tvEmail, tvStats, tvFacultyError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setupToolbar("My profile", true);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        user = db.getUser(session.getUserId());
        if (user == null) {
            finish();
            return;
        }

        tilName = findViewById(R.id.tilName);
        etName = findViewById(R.id.etName);
        spFaculty = findViewById(R.id.spFaculty);
        sbSpice = findViewById(R.id.sbSpice);
        tvSpice = findViewById(R.id.tvSpice);
        tvAvatar = findViewById(R.id.tvAvatar);
        tvHeaderName = findViewById(R.id.tvHeaderName);
        tvEmail = findViewById(R.id.tvEmail);
        tvStats = findViewById(R.id.tvStats);
        tvFacultyError = findViewById(R.id.tvFacultyError);

        String[] programs = getResources().getStringArray(R.array.study_programs);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, programs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFaculty.setAdapter(adapter);
        for (int i = 0; i < programs.length; i++) {
            if (programs[i].equals(user.faculty)) {
                spFaculty.setSelection(i);
                break;
            }
        }

        etName.setText(user.name);
        sbSpice.setProgress(user.spicePref);
        tvSpice.setText(Util.spiceLabel(user.spicePref));
        sbSpice.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSpice.setText(Util.spiceLabel(progress));
            }
        });

        bindHeader();

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnLogout).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Log out?")
                .setMessage("Your cart will be emptied.")
                .setPositiveButton("Log out", (dialog, which) -> logout())
                .setNegativeButton("Stay logged in", null)
                .show());
    }

    private void bindHeader() {
        String name = user.name != null ? user.name.trim() : "";
        String avatar = !name.isEmpty() ? name.substring(0, 1).toUpperCase() : "?";
        tvAvatar.setText(avatar);
        tvHeaderName.setText(name);
        String emailStr = user.email != null ? user.email : "";
        String roleStr = user.role != null ? user.role : "";
        tvEmail.setText(emailStr + (roleStr.isEmpty() ? "" : "  (" + roleStr + ")"));
        int orders = db.countOrders(user.id);
        tvStats.setText(orders + (orders == 1 ? " order placed" : " orders placed"));
    }

    private void save() {
        tilName.setError(null);
        String name = Util.text(etName);
        boolean ok = true;

        if (name.length() < 3) {
            tilName.setError("Enter your full name (at least 3 letters)");
            ok = false;
        }
        if (spFaculty.getSelectedItemPosition() == 0) {
            tvFacultyError.setVisibility(View.VISIBLE);
            ok = false;
        } else {
            tvFacultyError.setVisibility(View.GONE);
        }
        if (!ok) return;

        db.updateProfile(user.id, name, spFaculty.getSelectedItem().toString(), sbSpice.getProgress());
        user = db.getUser(user.id);
        bindHeader();
        Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        session.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
