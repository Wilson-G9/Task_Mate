package com.example.taskmate.ui.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import com.example.taskmate.data.TaskDatabase;
import com.example.taskmate.LoginActivity;
import com.example.taskmate.R;
import com.example.taskmate.data.AuthPreferences;

public class SettingsFragment extends Fragment {

    private static final String PREFS = "app_prefs";
    private static final String KEY_DARK = "dark_mode";

    public SettingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // ===== Account label (email/name) =====
        TextView tvEmail = view.findViewById(R.id.tvAccountEmail);
        tvEmail.setText(getAccountText());

        // ===== Dark mode =====
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, 0);
        SwitchCompat swDark = view.findViewById(R.id.switchDarkMode);

        boolean dark = prefs.getBoolean(KEY_DARK, false);
        swDark.setChecked(dark);

        swDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_DARK, isChecked).apply();

            int desired = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;

            if (AppCompatDelegate.getDefaultNightMode() != desired) {
                AppCompatDelegate.setDefaultNightMode(desired);
            }
        });


        // ===== Profile click -> show info dialog =====
        View rowProfile = view.findViewById(R.id.rowProfile);
        rowProfile.setOnClickListener(v -> showAccountDialog());

        // ===== Language  =====
        View rowLanguage = view.findViewById(R.id.rowLanguage);
        rowLanguage.setVisibility(View.GONE);


        // ===== About =====
        TextView tvVersion = view.findViewById(R.id.tvVersion);
        tvVersion.setText(getVersionText());

        View rowAbout = view.findViewById(R.id.rowAbout);
        rowAbout.setOnClickListener(v -> showAboutDialog());

        // ===== Logout =====
        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            AuthPreferences.logout(requireContext());
            TaskDatabase.getInstance(requireContext()).taskDao().deleteAll();
            AuthPreferences.logout(requireContext());

            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void showAccountDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Account")
                .setMessage(getAccountText())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showAboutDialog() {
        String msg = "Task Mate\n" + getVersionText();
        new AlertDialog.Builder(requireContext())
                .setTitle("About")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    private String getAccountText() {
        // Nếu AuthPreferences của bạn có hàm lấy email/name thì thay vào đây.
        // Ví dụ (tuỳ bạn đang lưu key nào):
        // String email = AuthPreferences.getEmail(requireContext());
        // return (email == null || email.isEmpty()) ? "Logged in" : email;

        return "Logged in";
    }

    private String getVersionText() {
        try {
            PackageInfo p = requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0);
            return "Version " + p.versionName;
        } catch (Exception e) {
            return "Version";
        }
    }
}
