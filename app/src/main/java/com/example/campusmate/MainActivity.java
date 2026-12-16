package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    private SessionManager sessionManager;
    private UserDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sessionManager = new SessionManager(this);
        if (sessionManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);

        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        dbHelper = new UserDatabaseHelper(this);

        initViews();
        setupToolbarAndDrawer();
        setupViewPagerAndTabs();
        updateDrawerHeader();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn()) {
            updateDrawerHeader();
        }
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
    }

    private void setupToolbarAndDrawer() {
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.menu_home, R.string.close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupViewPagerAndTabs() {
        MainPagerAdapter adapter = new MainPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.tab_home);
                    tab.setIcon(R.drawable.ic_home);
                    break;
                case 1:
                    tab.setText(R.string.tab_assignments);
                    tab.setIcon(R.drawable.ic_attendance);
                    break;
                case 2:
                    tab.setText(R.string.tab_notes);
                    tab.setIcon(R.drawable.ic_notes);
                    break;
                case 3:
                    tab.setText(R.string.tab_courses);
                    tab.setIcon(R.drawable.ic_courses);
                    break;
            }
        }).attach();
    }

    private void updateDrawerHeader() {
        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) return;

        TextView tvName = headerView.findViewById(R.id.tvNavHeaderName);
        TextView tvEmail = headerView.findViewById(R.id.tvNavHeaderEmail);

        if (tvName != null) tvName.setText(sessionManager.getFullName());
        if (tvEmail != null) tvEmail.setText(sessionManager.getEmail());
    }

    public void selectTab(int position) {
        if (viewPager != null && position >= 0 && position < 4) {
            viewPager.setCurrentItem(position, true);
        }
    }

    // ==================== OPTIONS MENU ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_home) {
            selectTab(0);
            return true;
        } else if (id == R.id.action_refresh) {
            Toast.makeText(this, "Refreshing Campus Data...", Toast.LENGTH_SHORT).show();
            setupViewPagerAndTabs();
            return true;
        } else if (id == R.id.action_profile) {
            openProfileScreen();
            return true;
        } else if (id == R.id.action_settings) {
            showSettingsDialog();
            return true;
        } else if (id == R.id.action_logout) {
            handleLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ==================== NAVIGATION DRAWER MENU ====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home || id == R.id.nav_dashboard) {
            selectTab(0);
        } else if (id == R.id.nav_assignments) {
            selectTab(1);
        } else if (id == R.id.nav_notes) {
            selectTab(2);
        } else if (id == R.id.nav_courses) {
            selectTab(3);
        } else if (id == R.id.nav_profile) {
            openProfileScreen();
        } else if (id == R.id.nav_settings) {
            showSettingsDialog();
        } else if (id == R.id.nav_logout) {
            handleLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void openProfileScreen() {
        Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
        startActivity(intent);
    }

    private void showSettingsDialog() {
        String msg = "CampusMate Student Companion App v1.0\n\n" +
                "• Theme: " + (sessionManager.isDarkMode() ? "Night Mode Active" : "Light Mode Active") + "\n" +
                "• Student: " + sessionManager.getFullName() + "\n" +
                "• Department: " + sessionManager.getDepartment() + "\n" +
                "• Database: Local SQLite (CampusMate.db)\n\n" +
                "Manage your night mode and personal info from Student Profile.";

        new AlertDialog.Builder(this)
                .setTitle("Application Settings")
                .setMessage(msg)
                .setPositiveButton("Open Profile", (dialog, which) -> openProfileScreen())
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void handleLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_msg)
                .setPositiveButton(R.string.btn_logout, (dialog, which) -> {
                    sessionManager.logoutUser();
                    Toast.makeText(this, R.string.msg_logout_success, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
