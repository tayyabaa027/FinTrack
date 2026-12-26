package com.example.personalexpensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotpasswordActivity extends AppCompatActivity {

    EditText edtForgotEmail;
    Button btnRecover;
    TextView txtBackLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgotpassword);

        edtForgotEmail = findViewById(R.id.edtForgotEmail);
        btnRecover = findViewById(R.id.btnRecover);
        txtBackLogin = findViewById(R.id.txtBackLogin);

        btnRecover.setOnClickListener(v -> {

            String email = edtForgotEmail.getText().toString().trim();

            if (email.isEmpty()) {
                edtForgotEmail.setError("Please enter your email");
                edtForgotEmail.requestFocus();
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtForgotEmail.setError("Enter a valid email");
                edtForgotEmail.requestFocus();
            } else if (!UserStore.exists(this, email)) {
                edtForgotEmail.setError("Email is not registered");
                edtForgotEmail.requestFocus();
            } else {
                Toast.makeText(this, "Recovery request accepted!",
                        Toast.LENGTH_LONG).show();

                Intent intent = new Intent(this, ResetpasswordActivity.class);
                intent.putExtra("email", email);
                startActivity(intent);
            }
        });

        txtBackLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}