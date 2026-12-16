package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextInputLayout tilForgotEmail;
    private TextInputEditText etForgotEmail;
    private MaterialButton btnVerifyAccount;

    private UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new UserDatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        tilForgotEmail = findViewById(R.id.tilForgotEmail);
        etForgotEmail = findViewById(R.id.etForgotEmail);
        btnVerifyAccount = findViewById(R.id.btnVerifyAccount);

        btnBack.setOnClickListener(v -> finish());

        btnVerifyAccount.setOnClickListener(v -> handleVerifyAccount());
    }

    private void handleVerifyAccount() {
        String email = etForgotEmail.getText() != null ? etForgotEmail.getText().toString().trim() : "";

        tilForgotEmail.setError(null);

        if (email.isEmpty()) {
            tilForgotEmail.setError(getString(R.string.err_empty_email));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilForgotEmail.setError(getString(R.string.err_invalid_email));
            return;
        }

        boolean exists = dbHelper.checkEmailExists(email);

        if (exists) {
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        } else {
            tilForgotEmail.setError(getString(R.string.err_email_not_found));
            Toast.makeText(this, R.string.err_email_not_found, Toast.LENGTH_SHORT).show();
        }
    }
}
