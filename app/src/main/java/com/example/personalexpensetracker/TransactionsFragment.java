package com.example.personalexpensetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Complete list; it can be reused later as the Transactions tab
public class TransactionsFragment extends Fragment {

    private final ArrayList<Expense> list = new ArrayList<>();
    private ExpenseAdapter adapter;
    private RecyclerView recycler;
    private TextView txtEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.activity_transactions, container, false);

        recycler = view.findViewById(R.id.recyclerTransactions);
        txtEmpty = view.findViewById(R.id.txtEmptyTransactions);

        adapter = new ExpenseAdapter(list,
                new TransactionActions(requireActivity(), this::refresh));
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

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

        list.clear();
        list.addAll(ExpenseStorage.loadExpenses(requireContext()));
        adapter.notifyDataSetChanged();

        recycler.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
        txtEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}