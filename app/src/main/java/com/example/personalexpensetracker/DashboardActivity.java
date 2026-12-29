package com.example.personalexpensetracker;

import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

// Main screen: toolbar, tabs and drawer around four sections
public class DashboardActivity extends AppCompatActivity {

    public static final int DASHBOARD = 0;
    public static final int TRANSACTIONS = 1;
    public static final int BUDGET = 2;
    public static final int PROFILE = 3;

    private static final String[] TITLES = {
            "Dashboard", "Transactions", "Budget", "Profile"
    };

    private static final int[] DRAWER_IDS = {
            R.id.navDashboard, R.id.navTransactions,
            R.id.navBudget, R.id.navProfile
    };

    private DrawerLayout drawer;
    private NavigationView navigationView;
    private TabLayout tabs;

    // Called when internet becomes available (also right away if already online)
    private final ConnectivityManager.NetworkCallback networkCallback =
            new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    runOnUiThread(() -> SyncManager.sync(DashboardActivity.this));
                }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawer = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        tabs = findViewById(R.id.tabLayout);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        keepClearOfSystemBars();

        // Hamburger icon
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        toggle.getDrawerArrowDrawable().setColor(Color.WHITE);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        // Tabs
        for (String title : TITLES) {
            tabs.addTab(tabs.newTab().setText(title));
        }
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadSection(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        // Drawer items
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawer.closeDrawer(GravityCompat.START);

            if (id == R.id.navAddExpense) {
                TransactionDialog.show(this, null,
                        () -> loadSection(tabs.getSelectedTabPosition()));
                return false;
            }
            if (id == R.id.navBrowser) {
                startActivity(new Intent(this, BrowserActivity.class));
                return false;
            }
            if (id == R.id.navLogout) {
                logout();
                return false;
            }
            for (int i = 0; i < DRAWER_IDS.length; i++) {
                if (DRAWER_IDS[i] == id) {
                    openSection(i);
                }
            }
            return true;
        });

        // Back closes the drawer first
        OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);
        drawer.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View view) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View view) {
                closeDrawer.setEnabled(false);
            }
        });

        openSection(savedInstanceState == null
                ? DASHBOARD
                : savedInstanceState.getInt("section", DASHBOARD));
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Reload the open section when new data arrives from the cloud
        SyncManager.setDataListener(() -> {
            if (!getSupportFragmentManager().isStateSaved()) {
                loadSection(tabs.getSelectedTabPosition());
            }
        });
        getSystemService(ConnectivityManager.class)
                .registerDefaultNetworkCallback(networkCallback);
    }

    @Override
    protected void onStop() {
        getSystemService(ConnectivityManager.class)
                .unregisterNetworkCallback(networkCallback);
        SyncManager.setDataListener(null);
        super.onStop();
    }

    private void keepClearOfSystemBars() {
        View appBar = findViewById(R.id.appBar);
        View container = findViewById(R.id.fragmentContainer);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainContent), (view, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    view.setPadding(bars.left, 0, bars.right, 0);
                    appBar.setPadding(0, bars.top, 0, 0);
                    container.setPadding(0, 0, 0, bars.bottom);
                    return windowInsets;
                });

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    public void openSection(int section) {
        if (tabs.getSelectedTabPosition() == section) {
            loadSection(section);
        } else {
            TabLayout.Tab tab = tabs.getTabAt(section);
            if (tab != null) {
                tab.select();
            }
        }
    }

    private void loadSection(int section) {
        Fragment fragment;
        if (section == TRANSACTIONS) {
            fragment = new TransactionsFragment();
        } else if (section == BUDGET) {
            fragment = new BudgetFragment();
        } else if (section == PROFILE) {
            fragment = new ProfileFragment();
        } else {
            fragment = new DashboardFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TITLES[section]);
        }
        navigationView.setCheckedItem(DRAWER_IDS[section]);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("section", tabs.getSelectedTabPosition());
    }

    public void logout() {
        // Transactions and budget stay saved
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showSettings() {
        new AlertDialog.Builder(this)
                .setTitle("Settings")
                .setItems(new String[]{"Delete all my transactions"},
                        (dialog, which) -> confirmDeleteAll())
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmDeleteAll() {
        new AlertDialog.Builder(this)
                .setTitle("Delete all transactions?")
                .setMessage("This cannot be undone.")
                .setPositiveButton("Delete all", (dialog, which) -> {
                    ExpenseStorage.deleteAll(this);
                    loadSection(tabs.getSelectedTabPosition());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // OPTIONS MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menuProfile) {
            openSection(PROFILE);
        } else if (id == R.id.menuTransactions) {
            openSection(TRANSACTIONS);
        } else if (id == R.id.menuSync) {
            SyncManager.sync(this, message ->
                    Toast.makeText(getApplicationContext(), message,
                            Toast.LENGTH_LONG).show());
        } else if (id == R.id.menuSettings) {
            showSettings();
        } else if (id == R.id.menuLogout) {
            logout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}