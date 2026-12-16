package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ProfileActivity extends AppCompatActivity {

    private ImageView btnProfileBack;
    private TextView tvProfileName, tvProfileDept, tvProfileStudentId, tvProfileEmail;
    private SwitchMaterial switchDarkMode;
    private MaterialButton btnEditProfile, btnLogout;

    private SessionManager sessionManager;
    private UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        dbHelper = new UserDatabaseHelper(this);

        initViews();
        loadProfileData();
        setupListeners();
    }

    private void initViews() {
        btnProfileBack = findViewById(R.id.btnProfileBack);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileDept = findViewById(R.id.tvProfileDept);
        tvProfileStudentId = findViewById(R.id.tvProfileStudentId);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadProfileData() {
        tvProfileName.setText(sessionManager.getFullName());
        tvProfileDept.setText(sessionManager.getDepartment());
        tvProfileStudentId.setText(sessionManager.getStudentId());
        tvProfileEmail.setText(sessionManager.getEmail());

        switchDarkMode.setChecked(sessionManager.isDarkMode());
    }

    private void setupListeners() {
        btnProfileBack.setOnClickListener(v -> finish());

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.edit_profile_title);

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        EditText etName = dialogView.findViewById(R.id.etEditName);
        Spinner spinnerDept = dialogView.findViewById(R.id.spinnerEditDept);

        etName.setText(sessionManager.getFullName());

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.department_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDept.setAdapter(adapter);

        String currentDept = sessionManager.getDepartment();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(currentDept)) {
                spinnerDept.setSelection(i);
                break;
            }
        }

        builder.setView(dialogView);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            int selectedPos = spinnerDept.getSelectedItemPosition();

            if (newName.isEmpty()) {
                Toast.makeText(this, R.string.err_empty_name, Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPos <= 0) {
                Toast.makeText(this, R.string.err_select_department, Toast.LENGTH_SHORT).show();
                return;
            }

            String newDept = spinnerDept.getSelectedItem().toString();
            String userEmail = sessionManager.getEmail();

            boolean updated = dbHelper.updateProfile(userEmail, newName, newDept);
            if (updated) {
                sessionManager.updateSession(newName, newDept);
                loadProfileData();
                Toast.makeText(this, R.string.msg_profile_updated, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_msg)
                .setPositiveButton(R.string.btn_logout, (dialog, which) -> handleLogout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void handleLogout() {
        sessionManager.logoutUser();
        Toast.makeText(this, R.string.msg_logout_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
