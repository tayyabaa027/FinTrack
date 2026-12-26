package com.example.personalexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetpasswordActivity extends AppCompatActivity {

    EditText edtNewPassword, edtConfirmNewPassword;
    Button btnUpdatePassword;
    TextView txtBackToLogin;

    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resetpassword);

        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmNewPassword = findViewById(R.id.edtConfirmNewPassword);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);
        txtBackToLogin = findViewById(R.id.txtBackToLogin);

        userEmail = getIntent().getStringExtra("email");

        btnUpdatePassword.setOnClickListener(v -> {

            String newPassword = edtNewPassword.getText().toString();
            String confirmPassword =
                    edtConfirmNewPassword.getText().toString();

            if (newPassword.isEmpty()) {
                showError(edtNewPassword, "Enter new password");
            } else if (newPassword.length() < 8) {
                showError(edtNewPassword,
                        "Password must be at least 8 characters");
            } else if (!newPassword.matches(".*[A-Z].*")) {
                showError(edtNewPassword, "Add at least one uppercase letter");
            } else if (!newPassword.matches(".*[a-z].*")) {
                showError(edtNewPassword, "Add at least one lowercase letter");
            } else if (!newPassword.matches(".*[0-9].*")) {
                showError(edtNewPassword, "Add at least one number");
            } else if (!newPassword.matches(".*[@#$%^&+=!].*")) {
                showError(edtNewPassword,
                        "Add at least one special character (@#$%&!)");
            } else if (confirmPassword.isEmpty()) {
                showError(edtConfirmNewPassword, "Confirm your new password");
            } else if (!newPassword.equals(confirmPassword)) {
                showError(edtConfirmNewPassword, "Passwords do not match");
            } else if (userEmail == null
                    || !UserStore.exists(this, userEmail)) {
                Toast.makeText(this, "Invalid recovery request",
                        Toast.LENGTH_LONG).show();
            } else {
                UserStore.updatePassword(this, userEmail, newPassword);

                Toast.makeText(this, "Password updated successfully!",
                        Toast.LENGTH_LONG).show();

                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        txtBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void showError(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
    }
}