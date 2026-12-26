package com.example.personalexpensetracker;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import java.util.Locale;

// View, Edit and Delete, shared by both menus and both lists
public class TransactionActions {

    private final Context context;
    private final Runnable onChanged;

    public TransactionActions(Context context, Runnable onChanged) {
        this.context = context;
        this.onChanged = onChanged;
    }

    public void viewDetails(Expense expense) {
        String message = String.format(
                Locale.getDefault(),
                "Title: %s\nType: %s\nCategory: %s\nAmount: Rs. %,.2f\nDate: %s",
                expense.getTitle(), expense.getType(), expense.getCategory(),
                expense.getAmount(), expense.getDate());

        new AlertDialog.Builder(context)
                .setTitle("Transaction Details")
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }

    public void edit(Expense expense) {
        TransactionDialog.show(context, expense, onChanged);
    }

    public void delete(Expense expense) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Transaction")
                .setMessage("Delete \"" + expense.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    ExpenseStorage.deleteExpense(context, expense.getId());
                    onChanged.run();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}