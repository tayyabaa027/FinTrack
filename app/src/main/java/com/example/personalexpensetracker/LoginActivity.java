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
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.setError("Enter a valid email address");
                edtEmail.requestFocus();
            }
            else if (password.isEmpty()) {
                edtPassword.setError("Please enter your password");
                edtPassword.requestFocus();
            }
            else {

                // Get registered user details
                SharedPreferences preferences =
                        getSharedPreferences("FinTrackData", MODE_PRIVATE);

                String savedEmail = preferences.getString("email", null);
                String savedPassword = preferences.getString("password", null);

                // Check whether account exists
                if (savedEmail == null || savedPassword == null) {

                    Toast.makeText(
                            LoginActivity.this,
                            "Account not found! Please register first.",
                            Toast.LENGTH_LONG
                    ).show();

                }
                else if (!email.equalsIgnoreCase(savedEmail)) {

                    edtEmail.setError("Email is not registered");
                    edtEmail.requestFocus();

                }
                else if (!password.equals(savedPassword)) {

                    edtPassword.setError("Incorrect password");
                    edtPassword.requestFocus();

                }
                else {

                    Toast.makeText(
                            LoginActivity.this,
                            "Login successful!",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            LoginActivity.this,
                            DashboardActivity.class
                    );

                    startActivity(intent);
                    finish();
                }
            }
        });

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        txtForgot.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    ForgotpasswordActivity.class
            );
            startActivity(intent);
        });
    }
}
