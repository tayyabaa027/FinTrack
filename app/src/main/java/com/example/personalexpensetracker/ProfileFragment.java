package com.example.personalexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.DateFormat;
import java.util.Date;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.activity_profile, container, false);

        SharedPreferences preferences = requireContext()
                .getSharedPreferences("FinTrackData", Context.MODE_PRIVATE);

        TextView txtName = view.findViewById(R.id.txtProfileName);
        TextView txtEmail = view.findViewById(R.id.txtProfileEmail);
        txtName.setText(preferences.getString("name", "User"));
        txtEmail.setText(preferences.getString("email", "Not available"));

        long lastSync = requireContext()
                .getSharedPreferences("FinTrackSync", Context.MODE_PRIVATE)
                .getLong("last_" + ExpenseStorage.currentOwner(requireContext()), 0);
        TextView txtLastSync = view.findViewById(R.id.txtLastSync);
        txtLastSync.setText(lastSync == 0
                ? "Not synced yet"
                : "Last synced: " + DateFormat.getDateTimeInstance()
                .format(new Date(lastSync)));

        DashboardActivity host = (DashboardActivity) requireActivity();
        view.findViewById(R.id.btnLogout)
                .setOnClickListener(v -> host.logout());
        view.findViewById(R.id.btnBackDashboard).setOnClickListener(v ->
                host.openSection(DashboardActivity.DASHBOARD));

        return view;
    }
}