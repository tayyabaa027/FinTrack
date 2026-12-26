package com.example.personalexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView txtRegister, txtForgot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        txtForgot = findViewById(R.id.txtForgot);

        btnLogin.setOnClickListener(v -> {

            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString();

            if (email.isEmpty()) {
                edtEmail.setError("Please enter your email");
                edtEmail.requestFocus();
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.setError("Enter a valid email address");
                edtEmail.requestFocus();
            } else if (password.isEmpty()) {
                edtPassword.setError("Please enter your password");
                edtPassword.requestFocus();
            } else if (!UserStore.exists(this, email)) {
                edtEmail.setError("Email is not registered");
                edtEmail.requestFocus();
            } else if (!UserStore.checkPassword(this, email, password)) {
                edtPassword.setError("Incorrect password");
                edtPassword.requestFocus();
            } else {
                UserStore.setLoggedIn(this, email);

                Toast.makeText(this, "Login successful!",
                        Toast.LENGTH_SHORT).show();

                // Remove Splash and Login from the back stack
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        txtRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        txtForgot.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotpasswordActivity.class)));
    }
}