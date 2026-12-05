
package com.example.personalexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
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
        edtConfirmNewPassword =
                findViewById(R.id.edtConfirmNewPassword);

        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);
        txtBackToLogin = findViewById(R.id.txtBackToLogin);

        userEmail = getIntent().getStringExtra("email");

        btnUpdatePassword.setOnClickListener(v -> {

            String newPassword =
                    edtNewPassword.getText().toString();

            String confirmPassword =
                    edtConfirmNewPassword.getText().toString();

            if (newPassword.isEmpty()) {
                edtNewPassword.setError("Enter new password");
                edtNewPassword.requestFocus();
            }

            else if (newPassword.length() < 8) {
                edtNewPassword.setError(
                        "Password must be at least 8 characters"
                );
                edtNewPassword.requestFocus();
            }
            else if (!newPassword.matches(".*[A-Z].*")) {
                edtNewPassword.setError(
                        "Add at least one uppercase letter"
                );
                edtNewPassword.requestFocus();
            }
            else if (!newPassword.matches(".*[a-z].*")) {
                edtNewPassword.setError(
                        "Add at least one lowercase letter"
                );
                edtNewPassword.requestFocus();
            }
            else if (!newPassword.matches(".*[0-9].*")) {
                edtNewPassword.setError(
                        "Add at least one number"
                );
                edtNewPassword.requestFocus();
            }
            else if (!newPassword.matches(".*[@#$%^&+=!].*")) {
                edtNewPassword.setError(
                        "Add at least one special character (@#$%&!)"
                );
                edtNewPassword.requestFocus();
            }

            else if (confirmPassword.isEmpty()) {
                edtConfirmNewPassword.setError(
                        "Confirm your new password"
                );
                edtConfirmNewPassword.requestFocus();
            }
            else if (!newPassword.equals(confirmPassword)) {
                edtConfirmNewPassword.setError(
                        "Passwords do not match"
                );
                edtConfirmNewPassword.requestFocus();
            }
            else {

                SharedPreferences preferences =
                        getSharedPreferences(
                                "FinTrackData",
                                MODE_PRIVATE
                        );

                String registeredEmail =
                        preferences.getString("email", "");

                if (userEmail == null ||
                        !userEmail.equalsIgnoreCase(registeredEmail)) {

                    Toast.makeText(
                            ResetpasswordActivity.this,
                            "Invalid recovery request",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                preferences.edit()
                        .putString("password", newPassword)
                        .apply();

                Toast.makeText(
                        ResetpasswordActivity.this,
                        "Password updated successfully!",
                        Toast.LENGTH_LONG
                ).show();

                Intent intent = new Intent(
                        ResetpasswordActivity.this,
                        LoginActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                finish();
            }
        });

        txtBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ResetpasswordActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }
}
