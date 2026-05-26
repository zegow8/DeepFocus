package com.example.pomodoroapp.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.widget.Button;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.service.TimerService;

public class TimerDialogHelper {

    public static void showStudyFinishedDialog(Context context, long studyDuration, long breakDuration, int userId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        android.view.View dialogView = android.view.LayoutInflater.from(context).inflate(R.layout.dialog_study_finished, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        Button btnStudyAgain = dialogView.findViewById(R.id.btn_study_again);
        Button btnTakeBreak = dialogView.findViewById(R.id.btn_take_break);
        Button btnDone = dialogView.findViewById(R.id.btn_done);

        AlertDialog dialog = builder.create();

        btnStudyAgain.setOnClickListener(v -> {
            dialog.dismiss();
            // Start belajar lagi
            Intent serviceIntent = new Intent(context, TimerService.class);
            serviceIntent.putExtra("study_duration", studyDuration);
            serviceIntent.putExtra("break_duration", breakDuration);
            serviceIntent.putExtra("user_id", userId);
            context.startService(serviceIntent);
        });

        btnTakeBreak.setOnClickListener(v -> {
            dialog.dismiss();
            // Start istirahat
            Intent serviceIntent = new Intent(context, TimerService.class);
            serviceIntent.putExtra("study_duration", studyDuration);
            serviceIntent.putExtra("break_duration", breakDuration);
            serviceIntent.putExtra("user_id", userId);
            context.startService(serviceIntent);
        });

        btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            // Selesai, stop service
        });

        dialog.show();
    }

    public static void showBreakFinishedDialog(Context context, long studyDuration, long breakDuration, int userId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        android.view.View dialogView = android.view.LayoutInflater.from(context).inflate(R.layout.dialog_break_finished, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        Button btnStudyAgain = dialogView.findViewById(R.id.btn_study_again);
        Button btnBreakAgain = dialogView.findViewById(R.id.btn_break_again);
        Button btnDone = dialogView.findViewById(R.id.btn_done);

        AlertDialog dialog = builder.create();

        btnStudyAgain.setOnClickListener(v -> {
            dialog.dismiss();
            // Belajar lagi
            Intent serviceIntent = new Intent(context, TimerService.class);
            serviceIntent.putExtra("study_duration", studyDuration);
            serviceIntent.putExtra("break_duration", breakDuration);
            serviceIntent.putExtra("user_id", userId);
            context.startService(serviceIntent);
        });

        btnBreakAgain.setOnClickListener(v -> {
            dialog.dismiss();
            // Istirahat lagi
            Intent serviceIntent = new Intent(context, TimerService.class);
            serviceIntent.putExtra("study_duration", studyDuration);
            serviceIntent.putExtra("break_duration", breakDuration);
            serviceIntent.putExtra("user_id", userId);
            context.startService(serviceIntent);
        });

        btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            // Selesai
        });

        dialog.show();
    }
}