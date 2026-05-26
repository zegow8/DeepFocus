package com.example.pomodoroapp.ui.main;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.ui.timer.TimerFragment;
import com.example.pomodoroapp.ui.preset.PresetFragment;
import com.example.pomodoroapp.ui.statistics.StatisticsFragment;
import com.example.pomodoroapp.ui.profile.ProfileFragment;
import com.example.pomodoroapp.ui.goals.GoalsFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Cek apakah user sudah login
        SharedPreferences prefs = getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        int currentUserId = prefs.getInt("current_user_id", -1);

        if (currentUserId == -1) {
            finish();
            return;
        }

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Set logo Clomato di toolbar
        setClomatoLogo();

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new TimerFragment())
                    .commit();
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_timer) {
                selectedFragment = new TimerFragment();
            } else if (itemId == R.id.nav_preset) {
                selectedFragment = new PresetFragment();
            } else if (itemId == R.id.nav_statistics) {
                selectedFragment = new StatisticsFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            } else if (itemId == R.id.nav_goals) {
                selectedFragment = new GoalsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }

    private void setClomatoLogo() {
        // Hapus title default
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Buat custom view untuk toolbar
        View logoView = LayoutInflater.from(this).inflate(R.layout.toolbar_clomato, null);
        toolbar.removeAllViews();
        toolbar.addView(logoView);
    }

    public void switchToTimerTab() {
        bottomNavigationView.setSelectedItemId(R.id.nav_timer);
    }
}