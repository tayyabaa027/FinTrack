package com.example.personalexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BudgetFragment extends Fragment {

    private TextView txtStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_budget, container, false);

        txtStatus = view.findViewById(R.id.txtBudgetStatus);
        EditText edtBudget = view.findViewById(R.id.edtBudget);

        view.findViewById(R.id.btnSaveBudget).setOnClickListener(v -> {
            double budget;
            try {
                budget = Double.parseDouble(
                        edtBudget.getText().toString().trim());
            } catch (NumberFormatException e) {
                edtBudget.setError("Enter a valid amount");
                return;
            }
            if (!Double.isFinite(budget) || budget <= 0) {
                edtBudget.setError("Amount must be above zero");
                return;
            }

            prefs().edit()
                    .putString(userKey(), String.valueOf(budget))
                    .apply();
            edtBudget.setText("");
            Toast.makeText(requireContext(), "Budget saved",
                    Toast.LENGTH_SHORT).show();
            refresh();
        });

        refresh();
        return view;
    }

    private SharedPreferences prefs() {
        return requireContext()
                .getSharedPreferences("FinTrackBudget", Context.MODE_PRIVATE);
    }

    // One budget per registered email
    private String userKey() {
        return requireContext()
                .getSharedPreferences("FinTrackData", Context.MODE_PRIVATE)
                .getString("email", "")
                .toLowerCase(Locale.ROOT);
    }

    private void refresh() {
        double budget = Double.parseDouble(prefs().getString(userKey(), "0"));

        // Dates are saved as "dd MMM yyyy", so match month and year
        String month = new SimpleDateFormat(" MMM yyyy", Locale.getDefault())
                .format(new Date());

        double spent = 0;
        for (Expense item : ExpenseStorage.loadExpenses(requireContext())) {
            if (!item.isIncome() && item.getDate().endsWith(month)) {
                spent += item.getAmount();
            }
        }

        String text = "Spent this month: " + money(spent);
        if (budget > 0) {
            text += "\nBudget: " + money(budget);
            text += spent > budget
                    ? "\nOver budget by " + money(spent - budget)
                    : "\nRemaining: " + money(budget - spent);
        } else {
            text += "\nNo budget set yet.";
        }
        txtStatus.setText(text);
    }

    private String money(double value) {
        return String.format(Locale.getDefault(), "Rs. %,.2f", value);
    }
}