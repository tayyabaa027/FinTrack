package com.example.personalexpensetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private final ArrayList<Expense> recentList = new ArrayList<>();
    private ExpenseAdapter adapter;
    private TextView txtBalance, txtIncome, txtExpenses, txtEmptyRecent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.activity_dashboard, container, false);

        txtBalance = view.findViewById(R.id.txtBalance);
        txtIncome = view.findViewById(R.id.txtIncome);
        txtExpenses = view.findViewById(R.id.txtExpenses);
        txtEmptyRecent = view.findViewById(R.id.txtEmptyRecent);

        RecyclerView recycler = view.findViewById(R.id.recyclerExpenses);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseAdapter(recentList,
                new TransactionActions(requireActivity(), this::refresh));
        recycler.setAdapter(adapter);

        DashboardActivity host = (DashboardActivity) requireActivity();

        view.findViewById(R.id.btnProfile).setOnClickListener(v ->
                host.openSection(DashboardActivity.PROFILE));
        view.findViewById(R.id.btnViewBudget).setOnClickListener(v ->
                host.openSection(DashboardActivity.BUDGET));
        view.findViewById(R.id.btnViewAll).setOnClickListener(v ->
                host.openSection(DashboardActivity.TRANSACTIONS));

        Button btnAdd = view.findViewById(R.id.btnAddExpense);
        btnAdd.setText("+ Add Transaction");
        btnAdd.setOnClickListener(v ->
                TransactionDialog.show(requireActivity(), null, this::refresh));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        if (getContext() == null) {
            return;
        }

        ArrayList<Expense> all = ExpenseStorage.loadExpenses(requireContext());

        double income = 0;
        double expenses = 0;
        for (Expense item : all) {
            if (item.isIncome()) {
                income += item.getAmount();
            } else {
                expenses += item.getAmount();
            }
        }

        txtIncome.setText(money(income));
        txtExpenses.setText(money(expenses));
        txtBalance.setText(money(income - expenses));

        recentList.clear();
        recentList.addAll(all.subList(0, Math.min(3, all.size())));
        adapter.notifyDataSetChanged();

        txtEmptyRecent.setVisibility(
                all.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String money(double value) {
        return String.format(Locale.getDefault(), "Rs. %,.2f", value);
    }
}