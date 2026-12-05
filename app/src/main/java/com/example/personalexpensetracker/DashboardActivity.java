
package com.example.personalexpensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    ImageButton btnProfile;
    Button btnAddExpense, btnViewBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnProfile = findViewById(R.id.btnProfile);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnViewBudget = findViewById(R.id.btnViewBudget);

        // Open Profile Screen
        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProfileActivity.class
            );
            startActivity(intent);
        });

        // Add Expense
        btnAddExpense.setOnClickListener(v -> {
            Toast.makeText(
                    DashboardActivity.this,
                    "Add Expense feature coming soon!",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // View Budget
        btnViewBudget.setOnClickListener(v -> {
            Toast.makeText(
                    DashboardActivity.this,
                    "Budget feature coming soon!",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}
