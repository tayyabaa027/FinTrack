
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
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtForgotEmail.setError("Enter a valid email");
                edtForgotEmail.requestFocus();
            }
            else {

                SharedPreferences preferences =
                        getSharedPreferences("FinTrackData", MODE_PRIVATE);

                String registeredEmail =
                        preferences.getString("email", "");

                if (!email.equalsIgnoreCase(registeredEmail)) {
                    edtForgotEmail.setError("Email is not registered");
                    edtForgotEmail.requestFocus();
                }
                else {
                    Toast.makeText(
                            ForgotpasswordActivity.this,
                            "Recovery request accepted!",
                            Toast.LENGTH_LONG
                    ).show();

                    Intent intent = new Intent(
                            ForgotpasswordActivity.this,
                            ResetpasswordActivity.class
                    );

                    intent.putExtra("email", email);
                    startActivity(intent);
                }
            }
        });

        txtBackLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ForgotpasswordActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }
}
