package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private ImageView btnResetBack;
    private TextInputLayout tilNewPassword, tilConfirmNewPassword;
    private TextInputEditText etNewPassword, etConfirmNewPassword;
    private MaterialButton btnResetPassword;

    private UserDatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = new UserDatabaseHelper(this);
        userEmail = getIntent().getStringExtra("email");

        btnResetBack = findViewById(R.id.btnResetBack);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmNewPassword = findViewById(R.id.tilConfirmNewPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        btnResetBack.setOnClickListener(v -> finish());

        btnResetPassword.setOnClickListener(v -> handleResetPassword());
    }

    private void handleResetPassword() {
        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmNewPassword.getText() != null ? etConfirmNewPassword.getText().toString().trim() : "";

        tilNewPassword.setError(null);
        tilConfirmNewPassword.setError(null);

        boolean isValid = true;

        if (newPassword.isEmpty()) {
            tilNewPassword.setError(getString(R.string.err_empty_password));
            isValid = false;
        } else if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.err_short_password));
            isValid = false;
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmNewPassword.setError(getString(R.string.err_empty_confirm_password));
            isValid = false;
        } else if (!newPassword.equals(confirmPassword)) {
            tilConfirmNewPassword.setError(getString(R.string.err_password_mismatch));
            isValid = false;
        }

        if (!isValid) return;

        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this, "Session error. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        boolean success = dbHelper.updatePassword(userEmail, newPassword);

        if (success) {
            Toast.makeText(this, R.string.msg_reset_success, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to update password.", Toast.LENGTH_SHORT).show();
        }
    }
}
