package com.example.pomodoroapp.ui.profile;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.User;
import com.example.pomodoroapp.ui.auth.LoginActivity;
import com.example.pomodoroapp.ui.landing.LandingActivity;
import com.example.pomodoroapp.utils.HashUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private TextView tvUsername;
    private Button btnChangeUsername;
    private Button btnChangePassword;
    private Switch swVibrate;
    private Button btnRingtone;
    private Button btnLogout;

    private AppDatabase database;
    private int currentUserId;
    private String currentRingtone = "default";
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData();
        setupListeners();
    }

    private void initViews(View view) {
        tvUsername = view.findViewById(R.id.tv_username);
        btnChangeUsername = view.findViewById(R.id.btn_change_username);
        btnChangePassword = view.findViewById(R.id.btn_change_password);
        swVibrate = view.findViewById(R.id.sw_vibrate);
        btnRingtone = view.findViewById(R.id.btn_ringtone);
        btnLogout = view.findViewById(R.id.btn_logout);
    }

    private void loadUserData() {
        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        database = AppDatabase.getInstance(getContext());

        executorService.execute(() -> {
            User user = database.userDao().getUserById(currentUserId);
            mainHandler.post(() -> {
                if (user != null) {
                    tvUsername.setText(user.getUsername());
                    swVibrate.setChecked(user.isVibrateEnabled());
                    currentRingtone = user.getDefaultRingtone();
                }
            });
        });
    }

    private void setupListeners() {
        btnChangeUsername.setOnClickListener(v -> showChangeUsernameDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        swVibrate.setOnCheckedChangeListener((buttonView, isChecked) -> saveVibrateSetting(isChecked));
        btnRingtone.setOnClickListener(v -> showRingtonePicker());
        btnLogout.setOnClickListener(v -> showLogoutConfirmDialog());
    }

    private void showChangeUsernameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_username, null);
        builder.setView(dialogView);

        EditText etNewUsername = dialogView.findViewById(R.id.et_new_username);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        btnSave.setOnClickListener(v -> {
            String newUsername = etNewUsername.getText().toString().trim();
            if (newUsername.isEmpty()) {
                Toast.makeText(getContext(), "Username tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newUsername.length() < 3) {
                Toast.makeText(getContext(), "Username minimal 3 karakter", Toast.LENGTH_SHORT).show();
                return;
            }

            executorService.execute(() -> {
                database.userDao().updateUsername(currentUserId, newUsername);
                mainHandler.post(() -> {
                    Toast.makeText(getContext(), "Username berhasil diubah", Toast.LENGTH_SHORT).show();
                    tvUsername.setText(newUsername);

                    // Update SharedPreferences
                    SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("current_username", newUsername);
                    editor.apply();

                    dialog.dismiss();
                });
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);

        EditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        EditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        btnSave.setOnClickListener(v -> {
            String oldPassword = etOldPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (oldPassword.isEmpty()) {
                Toast.makeText(getContext(), "Masukkan password lama", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.isEmpty()) {
                Toast.makeText(getContext(), "Masukkan password baru", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.length() < 4) {
                Toast.makeText(getContext(), "Password minimal 4 karakter", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(getContext(), "Password baru tidak sama", Toast.LENGTH_SHORT).show();
                return;
            }

            String hashedOldPassword = HashUtils.sha256(oldPassword);

            executorService.execute(() -> {
                User user = database.userDao().getUserById(currentUserId);
                if (user != null && user.getPasswordHash().equals(hashedOldPassword)) {
                    String hashedNewPassword = HashUtils.sha256(newPassword);
                    database.userDao().updatePassword(currentUserId, hashedOldPassword, hashedNewPassword);
                    mainHandler.post(() -> {
                        Toast.makeText(getContext(), "Password berhasil diubah", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
                } else {
                    mainHandler.post(() -> {
                        Toast.makeText(getContext(), "Password lama salah", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void saveVibrateSetting(boolean isChecked) {
        executorService.execute(() -> {
            database.userDao().updateVibrateEnabled(currentUserId, isChecked);
            mainHandler.post(() -> {
                Toast.makeText(getContext(), isChecked ? "Getar diaktifkan" : "Getar dinonaktifkan", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void showRingtonePicker() {
        Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Pilih Ringtone");
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                currentRingtone.equals("default") ? null : Uri.parse(currentRingtone));
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
        intent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);

        startActivityForResult(intent, 100);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && data != null) {
            Uri ringtoneUri = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            String ringtoneString = ringtoneUri != null ? ringtoneUri.toString() : "silent";

            executorService.execute(() -> {
                database.userDao().updateDefaultRingtone(currentUserId, ringtoneString);
                mainHandler.post(() -> {
                    currentRingtone = ringtoneString;
                    Toast.makeText(getContext(), "Ringtone berhasil diubah", Toast.LENGTH_SHORT).show();
                });
            });
        }
    }

    private void showLogoutConfirmDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin logout?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void performLogout() {
        // Hapus session
        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        // Balik ke Landing Page
        Intent intent = new Intent(getActivity(), LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}