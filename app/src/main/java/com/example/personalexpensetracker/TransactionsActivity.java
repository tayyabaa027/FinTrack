package com.example.personalexpensetracker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class TransactionsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(android.R.id.content, new TransactionsFragment())
                    .commit();
        }
    }
}