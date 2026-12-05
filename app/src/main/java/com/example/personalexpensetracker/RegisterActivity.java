
package com.example.personalexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText edtName, edtEmail, edtPassword, edtConfirmPassword;
    Button btnRegister;
    TextView txtLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> {

            String name = edtName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString();
            String confirmPassword =
                    edtConfirmPassword.getText().toString();

            if (name.isEmpty()) {
                edtName.setError("Enter your name");
                edtName.requestFocus();
            }
            else if (email.isEmpty()) {
                edtEmail.setError("Enter your email");
                edtEmail.requestFocus();
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.setError("Enter a valid email");
                edtEmail.requestFocus();
            }
            else if (password.isEmpty()) {
                edtPassword.setError("Enter your password");
                edtPassword.requestFocus();
            }

            else if (password.length() < 8) {
                edtPassword.setError("Password must be at least 8 characters");
                edtPassword.requestFocus();
            }
            else if (!password.matches(".*[A-Z].*")) {
                edtPassword.setError("Add at least one uppercase letter");
                edtPassword.requestFocus();
            }
            else if (!password.matches(".*[a-z].*")) {
                edtPassword.setError("Add at least one lowercase letter");
                edtPassword.requestFocus();
            }
            else if (!password.matches(".*[0-9].*")) {
                edtPassword.setError("Add at least one number");
                edtPassword.requestFocus();
            }
            else if (!password.matches(".*[@#$%^&+=!].*")) {
                edtPassword.setError("Add at least one special character (@#$%&!)");
                edtPassword.requestFocus();
            }
            else if (confirmPassword.isEmpty()) {
                edtConfirmPassword.setError("Confirm your password");
                edtConfirmPassword.requestFocus();
            }
            else if (!password.equals(confirmPassword)) {
                edtConfirmPassword.setError("Passwords do not match");
                edtConfirmPassword.requestFocus();
            }
            else {

                SharedPreferences preferences =
                        getSharedPreferences("FinTrackData", MODE_PRIVATE);

                preferences.edit()
                        .putString("name", name)
                        .putString("email", email)
                        .putString("password", password)
                        .apply();

                Toast.makeText(
                        RegisterActivity.this,
                        "Account created successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                Intent intent = new Intent(
                        RegisterActivity.this,
                        LoginActivity.class
                );

                intent.putExtra("registeredEmail", email);
                startActivity(intent);
                finish();
            }
        });

        txtLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
