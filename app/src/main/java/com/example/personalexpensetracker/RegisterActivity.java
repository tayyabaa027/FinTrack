package com.example.personalexpensetracker;

import android.content.Intent;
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
                showError(edtName, "Enter your name");
            } else if (email.isEmpty()) {
                showError(edtEmail, "Enter your email");
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError(edtEmail, "Enter a valid email");
            } else if (UserStore.exists(this, email)) {
                showError(edtEmail, "This email is already registered");
            } else if (password.isEmpty()) {
                showError(edtPassword, "Enter your password");
            } else if (password.length() < 8) {
                showError(edtPassword, "Password must be at least 8 characters");
            } else if (!password.matches(".*[A-Z].*")) {
                showError(edtPassword, "Add at least one uppercase letter");
            } else if (!password.matches(".*[a-z].*")) {
                showError(edtPassword, "Add at least one lowercase letter");
            } else if (!password.matches(".*[0-9].*")) {
                showError(edtPassword, "Add at least one number");
            } else if (!password.matches(".*[@#$%^&+=!].*")) {
                showError(edtPassword,
                        "Add at least one special character (@#$%&!)");
            } else if (confirmPassword.isEmpty()) {
                showError(edtConfirmPassword, "Confirm your password");
            } else if (!password.equals(confirmPassword)) {
                showError(edtConfirmPassword, "Passwords do not match");
            } else {
                UserStore.register(this, name, email, password);

                Toast.makeText(this, "Account created successfully!",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("registeredEmail", email);
                startActivity(intent);
                finish();
            }
        });

        txtLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void showError(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
    }
}