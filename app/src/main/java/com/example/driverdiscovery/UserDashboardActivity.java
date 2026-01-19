package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.HomeFragment;
import com.example.driverdiscovery.BookingsFragment;
import com.example.driverdiscovery.NotificationsFragment;
import com.example.driverdiscovery.UserProfileFragment;
import com.example.driverdiscovery.FirebaseHelper;

public class UserDashboardActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigation;
    private HomeFragment homeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is logged in
        if (FirebaseHelper.getCurrentUserId() == null) {
            startActivity(new Intent(this, UserMainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_user_dashboard);

        initViews();
        setupBottomNavigation();

        // Load default fragment (Home) and start location
        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            loadFragment(homeFragment);
        }
    }

    private void initViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                if (homeFragment == null) {
                    homeFragment = new HomeFragment();
                }
                fragment = homeFragment;
            } else if (itemId == R.id.nav_bookings) {
                fragment = new BookingsFragment();
            } else if (itemId == R.id.nav_notifications) {
                fragment = new NotificationsFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new UserProfileFragment();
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
        // If on home fragment, exit app
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (currentFragment instanceof HomeFragment) {
            super.onBackPressed();
        } else {
            // Go back to home
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }
}