package com.example.pomodoroapp.ui.goals;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.DailyGoal;
import com.example.pomodoroapp.data.database.entity.SessionLog;
import com.example.pomodoroapp.utils.TimeUtils;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GoalsFragment extends Fragment {

    private TextView tvDailyTarget, tvDailyProgress, tvDailyStatus;
    private ProgressBar pbDaily;
    private Button btnSetDailyTarget;
    private TextView tvWeeklyTarget, tvWeeklyProgress;
    private ProgressBar pbWeekly;
    private TextView tvQuote;

    private AppDatabase database;
    private int currentUserId;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private int dailyTargetMinutes = 120; // default 2 jam
    private int todayMinutes = 0;
    private int weeklyTargetMinutes = 600; // default 10 jam
    private int weekMinutes = 0;

    private String[] quotes = {
            "🚀 Kecil itu konsisten, bukan besar tapi sekali-sekali!",
            "💪 10 menit hari ini lebih baik dari 0 menit!",
            "🎯 Fokus pada proses, hasil akan mengikuti!",
            "📚 Setiap sesi belajar membuatmu lebih pintar!",
            "⭐ Kamu sudah hebat! Terus semangat!",
            "🔥 Jangan bandingkan dengan orang lain, bandingkan dengan dirimu kemarin!",
            "🎉 Selamat! Kamu sedang membangun kebiasaan baik!"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_goals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData();
        loadData();
        setupListeners();
    }

    private void initViews(View view) {
        tvDailyTarget = view.findViewById(R.id.tv_daily_target);
        tvDailyProgress = view.findViewById(R.id.tv_daily_progress);
        tvDailyStatus = view.findViewById(R.id.tv_daily_status);
        pbDaily = view.findViewById(R.id.pb_daily);
        btnSetDailyTarget = view.findViewById(R.id.btn_set_daily_target);
        tvWeeklyTarget = view.findViewById(R.id.tv_weekly_target);
        tvWeeklyProgress = view.findViewById(R.id.tv_weekly_progress);
        pbWeekly = view.findViewById(R.id.pb_weekly);
        tvQuote = view.findViewById(R.id.tv_quote);
    }

    private void loadUserData() {
        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        database = AppDatabase.getInstance(getContext());

        // Load saved daily target
        SharedPreferences goalPrefs = getActivity().getSharedPreferences("goal_prefs", Context.MODE_PRIVATE);
        dailyTargetMinutes = goalPrefs.getInt("daily_target_minutes", 120);
        weeklyTargetMinutes = goalPrefs.getInt("weekly_target_minutes", 600);
    }

    private void loadData() {
        executorService.execute(() -> {
            // Data hari ini
            long startOfDay = TimeUtils.getStartOfDay(System.currentTimeMillis());
            long endOfDay = TimeUtils.getEndOfDay(System.currentTimeMillis());
            Integer todaySec = database.sessionLogDao().getTotalStudySeconds(currentUserId, startOfDay, endOfDay);
            todayMinutes = (todaySec != null ? todaySec : 0) / 60;

            // Data minggu ini
            long startOfWeek = getStartOfWeek();
            long endOfWeek = getEndOfWeek();
            Integer weekSec = database.sessionLogDao().getTotalStudySeconds(currentUserId, startOfWeek, endOfWeek);
            weekMinutes = (weekSec != null ? weekSec : 0) / 60;

            // Simpan progress ke database DailyGoal
            String todayStr = TimeUtils.timestampToDate(System.currentTimeMillis());
            DailyGoal goal = database.dailyGoalDao().getGoalByDate(currentUserId, todayStr);
            if (goal == null) {
                goal = new DailyGoal(currentUserId, todayStr, dailyTargetMinutes * 60, todayMinutes * 60);
                database.dailyGoalDao().insert(goal);
            } else {
                goal.setAchievedSeconds(todayMinutes * 60);
                database.dailyGoalDao().update(goal);
            }

            mainHandler.post(() -> updateUI());
        });
    }

    private void updateUI() {
        // Daily
        tvDailyTarget.setText("Target: " + dailyTargetMinutes + " menit");
        int dailyProgressPercent = (todayMinutes * 100) / Math.max(dailyTargetMinutes, 1);
        pbDaily.setProgress(Math.min(dailyProgressPercent, 100));
        tvDailyProgress.setText(todayMinutes + " / " + dailyTargetMinutes + " menit");

        if (todayMinutes >= dailyTargetMinutes) {
            tvDailyStatus.setText("✅ Tercapai! Selamat!");
            tvDailyStatus.setTextColor(getResources().getColor(R.color.accent));
        } else {
            tvDailyStatus.setText("⚠️ " + (dailyTargetMinutes - todayMinutes) + " menit lagi");
            tvDailyStatus.setTextColor(getResources().getColor(R.color.study_color));
        }

        // Weekly
        tvWeeklyTarget.setText("Target: " + weeklyTargetMinutes + " menit");
        int weeklyProgressPercent = (weekMinutes * 100) / Math.max(weeklyTargetMinutes, 1);
        pbWeekly.setProgress(Math.min(weeklyProgressPercent, 100));
        tvWeeklyProgress.setText(weekMinutes + " / " + weeklyTargetMinutes + " menit");

        // Quote
        int quoteIndex = Math.min(todayMinutes / 30, quotes.length - 1);
        tvQuote.setText(quotes[quoteIndex]);
    }

    private void setupListeners() {
        btnSetDailyTarget.setOnClickListener(v -> showSetDailyTargetDialog());
    }

    private void showSetDailyTargetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_target, null);
        builder.setView(dialogView);

        EditText etTarget = dialogView.findViewById(R.id.et_target_minutes);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        etTarget.setText(String.valueOf(dailyTargetMinutes));

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            try {
                int newTarget = Integer.parseInt(etTarget.getText().toString());
                if (newTarget < 1) {
                    Toast.makeText(getContext(), "Target minimal 1 menit", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (newTarget > 1440) {
                    Toast.makeText(getContext(), "Target maksimal 1440 menit (24 jam)", Toast.LENGTH_SHORT).show();
                    return;
                }

                dailyTargetMinutes = newTarget;
                SharedPreferences goalPrefs = getActivity().getSharedPreferences("goal_prefs", Context.MODE_PRIVATE);
                goalPrefs.edit().putInt("daily_target_minutes", dailyTargetMinutes).apply();

                // Update database DailyGoal
                executorService.execute(() -> {
                    String todayStr = TimeUtils.timestampToDate(System.currentTimeMillis());
                    DailyGoal goal = database.dailyGoalDao().getGoalByDate(currentUserId, todayStr);
                    if (goal != null) {
                        goal.setTargetSeconds(dailyTargetMinutes * 60);
                        database.dailyGoalDao().update(goal);
                    }
                    mainHandler.post(() -> {
                        loadData();
                        dialog.dismiss();
                        Toast.makeText(getContext(), "Target harian diperbarui", Toast.LENGTH_SHORT).show();
                    });
                });
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Masukkan angka yang valid", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private long getStartOfWeek() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

//    private int getTotalStudySeconds(long startTime, long endTime) {
//        Integer seconds = database.sessionLogDao().getTotalStudySeconds(currentUserId, startTime, endTime);
//        return seconds != null ? seconds : 0;
//    } ora penting bos -Huga

    private long getEndOfWeek() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek() + 6);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}