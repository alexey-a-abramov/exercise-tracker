package com.example.myfirstapp.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myfirstapp.R;
import com.example.myfirstapp.ui.history.HistoryFragment;
import com.example.myfirstapp.ui.session.ActiveSessionActivity;
import com.example.myfirstapp.ui.settings.SettingsActivity;
import com.example.myfirstapp.ui.stats.StatsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Main dashboard activity with bottom navigation
 * Hosts Dashboard, History, and Stats fragments
 */
public class DashboardActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private BottomNavigationView bottomNavigation;
    private FloatingActionButton fabStartWorkout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        // Initialize views
        viewPager = findViewById(R.id.viewPager);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        fabStartWorkout = findViewById(R.id.fabStartWorkout);

        // Setup ViewPager2 with adapter
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Disable swipe to prevent accidental navigation
        viewPager.setUserInputEnabled(false);

        // Sync ViewPager with BottomNavigation
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
                        break;
                    case 1:
                        bottomNavigation.setSelectedItemId(R.id.nav_history);
                        break;
                    case 2:
                        bottomNavigation.setSelectedItemId(R.id.nav_stats);
                        break;
                }
            }
        });

        // Handle bottom navigation item selection
        bottomNavigation.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_dashboard) {
                    viewPager.setCurrentItem(0, false);
                    return true;
                } else if (itemId == R.id.nav_history) {
                    viewPager.setCurrentItem(1, false);
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    viewPager.setCurrentItem(2, false);
                    return true;
                }
                return false;
            }
        });

        // FAB click handler - start workout session
        fabStartWorkout.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ActiveSessionActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh dashboard when returning from active session
        // The fragments will handle their own refresh logic
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * ViewPager2 adapter for dashboard fragments
     */
    private static class ViewPagerAdapter extends FragmentStateAdapter {

        public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new DashboardFragment();
                case 1:
                    return new HistoryFragment();
                case 2:
                    return new StatsFragment();
                default:
                    return new DashboardFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 3; // Dashboard, History, Stats
        }
    }
}
