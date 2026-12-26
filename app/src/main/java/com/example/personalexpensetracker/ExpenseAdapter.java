package com.example.personalexpensetracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class ExpenseAdapter
        extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private final List<Expense> expenseList;
    private final TransactionActions actions;

    public ExpenseAdapter(List<Expense> expenseList, TransactionActions actions) {
        this.expenseList = expenseList;
        this.actions = actions;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);

        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ExpenseViewHolder holder, int position) {

        Expense expense = expenseList.get(position);
        boolean income = expense.isIncome();
        int color = Color.parseColor(income ? "#087A43" : "#D65A5A");

        holder.txtTitle.setText(expense.getTitle());
        holder.txtCategory.setText(expense.getCategory());
        holder.txtDate.setText(expense.getDate());

        holder.txtType.setText(income ? "↑ Income" : "↓ Expense");
        holder.txtType.setTextColor(color);

        holder.txtAmount.setText(String.format(
                Locale.getDefault(),
                "%s Rs. %,.2f",
                income ? "+" : "-",
                expense.getAmount()
        ));
        holder.txtAmount.setTextColor(color);

        // POPUP MENU: three-dot button
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.transaction_popup_menu);
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popupView) {
                    actions.viewDetails(expense);
                } else if (id == R.id.popupEdit) {
                    actions.edit(expense);
                } else if (id == R.id.popupDelete) {
                    actions.delete(expense);
                }
                return true;
            });
            popup.show();
        });

        // CONTEXT MENU: long press on the row
        holder.itemView.setOnCreateContextMenuListener((menu, v, menuInfo) -> {
            new MenuInflater(v.getContext())
                    .inflate(R.menu.transaction_context_menu, menu);
            menu.setHeaderTitle(expense.getTitle());

            menu.findItem(R.id.contextEdit).setOnMenuItemClickListener(item -> {
                actions.edit(expense);
                return true;
            });
            menu.findItem(R.id.contextDelete).setOnMenuItemClickListener(item -> {
                actions.delete(expense);
                return true;
            });
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {

        final TextView txtTitle, txtCategory, txtType, txtAmount, txtDate;
        final ImageButton btnMore;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtExpenseTitle);
            txtCategory = itemView.findViewById(R.id.txtExpenseCategory);
            txtType = itemView.findViewById(R.id.txtTransactionType);
            txtAmount = itemView.findViewById(R.id.txtExpenseAmount);
            txtDate = itemView.findViewById(R.id.txtExpenseDate);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}