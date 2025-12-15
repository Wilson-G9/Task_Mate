package com.example.taskmate;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.taskmate.data.AuthPreferences;
import com.example.taskmate.ui.analysis.AnalysisFragment;
import com.example.taskmate.ui.calendar.CalendarFragment;
import com.example.taskmate.ui.home.HomeFragment;
import com.example.taskmate.ui.settings.SettingsFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (AuthPreferences.token(this) == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        setSupportActionBar(toolbar);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                setToolbarTitle("Home");
                switchFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_calendar) {
                setToolbarTitle("Calendar");
                switchFragment(new CalendarFragment());
                return true;
            } else if (id == R.id.nav_add) {
                // Tab Add: mở màn thêm Task, không giữ trạng thái chọn
                Intent intent = new Intent(MainActivity.this, TaskDetailActivity.class);
                startActivity(intent);
                return false; // nav sẽ quay lại tab đang chọn trước đó
            } else if (id == R.id.nav_analysis) {
                setToolbarTitle("Analysis");
                switchFragment(new AnalysisFragment());
                return true;
            } else if (id == R.id.nav_settings) {
                setToolbarTitle("Settings");
                switchFragment(new SettingsFragment());
                return true;
            }
            return false;
        });

        // Lần đầu vào: mở Home
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void switchFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.containerMain, fragment)
                .commit();
    }

    private void setToolbarTitle(String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }
}
