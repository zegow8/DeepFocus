package com.example.pomodoroapp.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.SessionLog;
import com.example.pomodoroapp.ui.main.MainActivity;

public class TimerService extends Service {

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis;
    private long studyDuration;
    private long breakDuration;
    private boolean isStudySession = true;
    private int userId;
    private AppDatabase database;

    private static final String CHANNEL_ID = "pomodoro_timer_channel";
    private static final int NOTIFICATION_ID = 1;

    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        database = AppDatabase.getInstance(this);
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            studyDuration = intent.getLongExtra("study_duration", 25 * 60 * 1000);
            breakDuration = intent.getLongExtra("break_duration", 5 * 60 * 1000);
            userId = intent.getIntExtra("user_id", -1);

            // Check if there's saved state
            SharedPreferences prefs = getSharedPreferences("timer_status", MODE_PRIVATE);
            boolean hasSavedState = prefs.getBoolean("has_state", false);

            if (hasSavedState) {
                timeLeftInMillis = prefs.getLong("remaining_time", studyDuration);
                isStudySession = prefs.getBoolean("is_study_session", true);
                startTimer();
            } else {
                // Start new study session
                timeLeftInMillis = studyDuration;
                isStudySession = true;
                startTimer();
            }
        }

        // Start foreground service
        startForeground(NOTIFICATION_ID, getNotification("Timer berjalan", formatTime(timeLeftInMillis)));

        return START_NOT_STICKY;
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                saveTimerState();
                updateNotification(formatTime(timeLeftInMillis));
            }

            @Override
            public void onFinish() {
                if (isStudySession) {
                    // Study finished - show dialog via notification
                    showStudyFinishedDialog();
                } else {
                    // Break finished
                    showBreakFinishedDialog();
                }
            }
        }.start();
    }

    private void showStudyFinishedDialog() {
        // Save session first
        saveSessionLog(studyDuration / 1000);

        // Clear timer state
        clearTimerState();

        // Stop service
        stopForeground(true);
        stopSelf();

        // Send broadcast to show dialog in MainActivity
        Intent intent = new Intent("TIMER_FINISHED");
        intent.putExtra("type", "STUDY_FINISHED");
        intent.putExtra("study_duration", studyDuration);
        intent.putExtra("break_duration", breakDuration);
        intent.putExtra("user_id", userId);
        sendBroadcast(intent);

        // Show notification
        showNotificationWithActions("WAKTU BELAJAR HABIS! 🎉", "Pilih aksi selanjutnya");
    }

    private void showBreakFinishedDialog() {
        // Save break session
        saveBreakLog(breakDuration / 1000);

        // Clear timer state
        clearTimerState();

        // Stop service
        stopForeground(true);
        stopSelf();

        // Send broadcast to show dialog
        Intent intent = new Intent("TIMER_FINISHED");
        intent.putExtra("type", "BREAK_FINISHED");
        intent.putExtra("study_duration", studyDuration);
        intent.putExtra("break_duration", breakDuration);
        intent.putExtra("user_id", userId);
        sendBroadcast(intent);

        // Show notification
        showNotificationWithActions("ISTIRAHAT HABIS! ⏰", "Pilih aksi selanjutnya");
    }

    private void saveSessionLog(long studySeconds) {
        new Thread(() -> {
            SessionLog log = new SessionLog(
                    userId,
                    System.currentTimeMillis(),
                    (int) studySeconds,
                    (int) (breakDuration / 1000),
                    true
            );
            database.sessionLogDao().insert(log);
        }).start();
    }

    private void saveBreakLog(long breakSeconds) {
        // Just save break completion (optional)
    }

    private void saveTimerState() {
        SharedPreferences prefs = getSharedPreferences("timer_status", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong("remaining_time", timeLeftInMillis);
        editor.putBoolean("is_study_session", isStudySession);
        editor.putBoolean("is_running", true);
        editor.putBoolean("has_state", true);
        editor.apply();
    }

    private void clearTimerState() {
        SharedPreferences prefs = getSharedPreferences("timer_status", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }

    private void showNotificationWithActions(String title, String content) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_timer)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        manager.notify(NOTIFICATION_ID + 1, notification);
    }

    private void updateNotification(String timeLeft) {
        Notification notification = getNotification("Timer berjalan: " + timeLeft, timeLeft);
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(NOTIFICATION_ID, notification);
    }

    private Notification getNotification(String title, String content) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(content)
                .setSmallIcon(R.drawable.ic_timer)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private String formatTime(long millis) {
        int hours = (int) (millis / 1000) / 3600;
        int minutes = (int) ((millis / 1000) % 3600) / 60;
        int seconds = (int) (millis / 1000) % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Pomodoro Timer",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi timer belajar dan istirahat");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}