package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.AdminDriversFragment;
import com.example.driverdiscovery.AdminUsersFragment;
import com.example.driverdiscovery.AdminNotificationsFragment;
import com.example.driverdiscovery.AdminProfileFragment;
import com.example.driverdiscovery.AdminFirebaseHelper;

public class AdminDashboardActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigation;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if admin is logged in
        if (AdminFirebaseHelper.getCurrentAdminId() == null) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        initViews();
        setupBottomNavigation();

        // Load default fragment (Drivers for verification)
        if (savedInstanceState == null) {
            loadFragment(new AdminDriversFragment());
        }
    }

    private void initViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_admin_drivers) {
                fragment = new AdminDriversFragment();
            } else if (itemId == R.id.nav_admin_users) {
                fragment = new AdminUsersFragment();
            } else if (itemId == R.id.nav_admin_notifications) {
                fragment = new AdminNotificationsFragment();
            } else if (itemId == R.id.nav_admin_profile) {
                fragment = new AdminProfileFragment();
            }

            return fragment != null && loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    public void onBackPressed() {
        // If on drivers fragment, exit app
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (currentFragment instanceof AdminDriversFragment) {
            super.onBackPressed();
        } else {
            // Go back to drivers
            bottomNavigation.setSelectedItemId(R.id.nav_admin_drivers);
        }
    }
}