package com.example.personalexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView txtProfileName, txtProfileEmail;
    Button btnLogout, btnBackDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        btnLogout = findViewById(R.id.btnLogout);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);

        SharedPreferences preferences =
                getSharedPreferences("FinTrackData", MODE_PRIVATE);

        String name = preferences.getString("name", "User");
        String email = preferences.getString("email", "Not available");

        txtProfileName.setText(name);
        txtProfileEmail.setText(email);

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnBackDashboard.setOnClickListener(v -> {
            finish();
        });
    }
}