package com.example.personalexpensetracker;

import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

// One dialog for both adding and editing a transaction
public class TransactionDialog {

    private static final String[] EXPENSE_CATEGORIES = {
            "Food", "Bills", "Travel", "Shopping",
            "Health", "Education", "Other"
    };

    private static final String[] INCOME_CATEGORIES = {
            "Salary", "Business", "Gift", "Other"
    };

    private static ArrayAdapter<String> items(Context context, String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    // Pass existing = null to add a new transaction
    public static void show(Context context, Expense existing, Runnable onSaved) {

        Spinner spinnerType = new Spinner(context);
        spinnerType.setAdapter(items(context, new String[]{
                Expense.TYPE_EXPENSE, Expense.TYPE_INCOME}));

        EditText editTitle = new EditText(context);
        editTitle.setHint("Title");

        EditText editAmount = new EditText(context);
        editAmount.setHint("Amount");
        editAmount.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        Spinner spinnerCategory = new Spinner(context);

        if (existing != null) {
            spinnerType.setSelection(existing.isIncome() ? 1 : 0);
            editTitle.setText(existing.getTitle());
            editAmount.setText(
                    BigDecimal.valueOf(existing.getAmount()).toPlainString());
        }

        spinnerType.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view, int position, long id) {
                        String[] categories = position == 1
                                ? INCOME_CATEGORIES : EXPENSE_CATEGORIES;
                        spinnerCategory.setAdapter(items(context, categories));

                        if (existing != null
                                && existing.isIncome() == (position == 1)) {
                            int index = Arrays.asList(categories)
                                    .indexOf(existing.getCategory());
                            if (index >= 0) {
                                spinnerCategory.setSelection(index);
                            }
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20
                * context.getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);
        layout.addView(spinnerType);
        layout.addView(editTitle);
        layout.addView(editAmount);
        layout.addView(spinnerCategory);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(existing == null
                        ? "Add Transaction" : "Edit Transaction")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {

                            String title = editTitle.getText().toString().trim();
                            if (title.isEmpty()) {
                                editTitle.setError("Enter a title");
                                return;
                            }

                            double amount;
                            try {
                                amount = Double.parseDouble(
                                        editAmount.getText().toString().trim());
                            } catch (NumberFormatException e) {
                                editAmount.setError("Enter a valid amount");
                                return;
                            }

                            if (!Double.isFinite(amount) || amount <= 0) {
                                editAmount.setError("Amount must be above zero");
                                return;
                            }

                            Object category = spinnerCategory.getSelectedItem();
                            if (category == null) {
                                return;
                            }

                            // Editing keeps the original ID and date
                            String id = existing == null
                                    ? UUID.randomUUID().toString()
                                    : existing.getId();
                            String date = existing == null
                                    ? new SimpleDateFormat("dd MMM yyyy",
                                    Locale.getDefault()).format(new Date())
                                    : existing.getDate();

                            Expense expense = new Expense(
                                    id, title, category.toString(), amount, date,
                                    spinnerType.getSelectedItem().toString());

                            if (existing == null) {
                                ExpenseStorage.addExpense(context, expense);
                            } else {
                                ExpenseStorage.updateExpense(context, expense);
                            }

                            dialog.dismiss();
                            onSaved.run();
                        }));

        dialog.show();
    }
}