package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilStudentId, tilRegEmail, tilRegPassword, tilConfirmPassword;
    private TextInputEditText etFullName, etStudentId, etRegEmail, etRegPassword, etConfirmPassword;
    private Spinner spinnerDepartment;
    private MaterialButton btnRegister;
    private TextView tvSignIn;

    private UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new UserDatabaseHelper(this);

        initViews();
        setupSpinner();
        setupListeners();
    }

    private void initViews() {
        tilFullName = findViewById(R.id.tilFullName);
        tilStudentId = findViewById(R.id.tilStudentId);
        tilRegEmail = findViewById(R.id.tilRegEmail);
        tilRegPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etFullName = findViewById(R.id.etFullName);
        etStudentId = findViewById(R.id.etStudentId);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        btnRegister = findViewById(R.id.btnRegister);
        tvSignIn = findViewById(R.id.tvSignIn);
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.department_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDepartment.setAdapter(adapter);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> handleRegistration());

        tvSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void handleRegistration() {
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String studentId = etStudentId.getText() != null ? etStudentId.getText().toString().trim() : "";
        String email = etRegEmail.getText() != null ? etRegEmail.getText().toString().trim() : "";
        String password = etRegPassword.getText() != null ? etRegPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";
        int selectedDeptPos = spinnerDepartment.getSelectedItemPosition();

        clearErrors();

        boolean isValid = true;

        if (fullName.isEmpty()) {
            tilFullName.setError(getString(R.string.err_empty_name));
            isValid = false;
        }

        if (studentId.isEmpty()) {
            tilStudentId.setError(getString(R.string.err_empty_student_id));
            isValid = false;
        }

        if (email.isEmpty()) {
            tilRegEmail.setError(getString(R.string.err_empty_email));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilRegEmail.setError(getString(R.string.err_invalid_email));
            isValid = false;
        }

        if (selectedDeptPos <= 0) {
            Toast.makeText(this, R.string.err_select_department, Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (password.isEmpty()) {
            tilRegPassword.setError(getString(R.string.err_empty_password));
            isValid = false;
        } else if (password.length() < 6) {
            tilRegPassword.setError(getString(R.string.err_short_password));
            isValid = false;
        }

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError(getString(R.string.err_empty_confirm_password));
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.err_password_mismatch));
            isValid = false;
        }

        if (!isValid) return;

        if (dbHelper.checkEmailExists(email)) {
            tilRegEmail.setError(getString(R.string.err_user_exists));
            Toast.makeText(this, R.string.err_user_exists, Toast.LENGTH_SHORT).show();
            return;
        }

        String department = spinnerDepartment.getSelectedItem().toString();
        User newUser = new User(fullName, studentId, email, password, department);

        boolean success = dbHelper.registerUser(newUser);

        if (success) {
            Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearErrors() {
        tilFullName.setError(null);
        tilStudentId.setError(null);
        tilRegEmail.setError(null);
        tilRegPassword.setError(null);
        tilConfirmPassword.setError(null);
    }
}
