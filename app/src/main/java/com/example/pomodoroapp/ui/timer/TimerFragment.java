package com.example.pomodoroapp.ui.timer;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.Preset;
import com.example.pomodoroapp.data.database.entity.SessionLog;
import com.example.pomodoroapp.utils.TimeUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TimerFragment extends Fragment {

    private TextView tvCountdown;
    private EditText etStudyHour, etStudyMinute, etStudySecond;
    private EditText etBreakHour, etBreakMinute, etBreakSecond;
    private Button btnStart;
    private ProgressBar progressBar;
    private TextView tvTotalToday;
    private RecyclerView rvPresetCepat;

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private boolean isStudySession = true;
    private long timeLeftInMillis;
    private long studyDurationMillis = 0;
    private long breakDurationMillis = 0;
    private long totalStudyDurationMillis;
    private boolean waitingForChoice = false;

    private AppDatabase database;
    private int currentUserId;
    private PresetCepatAdapter presetAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData();
        loadPresets();
        loadTotalToday();
        setupListeners();
        resetToDefault();
    }

    private void initViews(View view) {
        tvCountdown = view.findViewById(R.id.tv_countdown);
        etStudyHour = view.findViewById(R.id.et_study_hour);
        etStudyMinute = view.findViewById(R.id.et_study_minute);
        etStudySecond = view.findViewById(R.id.et_study_second);
        etBreakHour = view.findViewById(R.id.et_break_hour);
        etBreakMinute = view.findViewById(R.id.et_break_minute);
        etBreakSecond = view.findViewById(R.id.et_break_second);
        btnStart = view.findViewById(R.id.btn_start);
        progressBar = view.findViewById(R.id.progress_bar);
        tvTotalToday = view.findViewById(R.id.tv_total_today);
        rvPresetCepat = view.findViewById(R.id.rv_preset_cepat);

        rvPresetCepat.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadUserData() {
        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        database = AppDatabase.getInstance(getContext());

        SharedPreferences timerPrefs = getActivity().getSharedPreferences("timer_prefs", Context.MODE_PRIVATE);
        studyDurationMillis = timerPrefs.getLong("study_duration", 0);
        breakDurationMillis = timerPrefs.getLong("break_duration", 0);
    }

    private void resetToDefault() {
        isTimerRunning = false;
        isStudySession = true;
        timeLeftInMillis = 0;
        waitingForChoice = false;

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        updateTimeInputs();
        tvCountdown.setText("00:00:00");
        btnStart.setText("MULAI BELAJAR");
        btnStart.setEnabled(true);
        disableInputs(false);
        progressBar.setProgress(0);
    }

    private void updateTimeInputs() {
        long studySeconds = studyDurationMillis / 1000;
        etStudyHour.setText(String.format(Locale.getDefault(), "%02d", studySeconds / 3600));
        etStudyMinute.setText(String.format(Locale.getDefault(), "%02d", (studySeconds % 3600) / 60));
        etStudySecond.setText(String.format(Locale.getDefault(), "%02d", studySeconds % 60));

        long breakSeconds = breakDurationMillis / 1000;
        etBreakHour.setText(String.format(Locale.getDefault(), "%02d", breakSeconds / 3600));
        etBreakMinute.setText(String.format(Locale.getDefault(), "%02d", (breakSeconds % 3600) / 60));
        etBreakSecond.setText(String.format(Locale.getDefault(), "%02d", breakSeconds % 60));
    }

    private void loadPresets() {
        new Thread(() -> {
            try {
                List<Preset> allPresets = database.presetDao().getPresetsByUserId(currentUserId);
                List<Preset> topPresets = new ArrayList<>();

                if (allPresets != null && !allPresets.isEmpty()) {
                    int size = allPresets.size();
                    if (size >= 2) {
                        topPresets.add(allPresets.get(size - 2));
                        topPresets.add(allPresets.get(size - 1));
                    } else {
                        topPresets.addAll(allPresets);
                    }
                }

                final List<Preset> finalTopPresets = topPresets;
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        presetAdapter = new PresetCepatAdapter(finalTopPresets);
                        rvPresetCepat.setAdapter(presetAdapter);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadTotalToday() {
        new Thread(() -> {
            long startOfDay = TimeUtils.getStartOfDay(System.currentTimeMillis());
            long endOfDay = TimeUtils.getEndOfDay(System.currentTimeMillis());
            Integer totalSeconds = database.sessionLogDao().getTotalStudySeconds(currentUserId, startOfDay, endOfDay);
            int total = totalSeconds != null ? totalSeconds : 0;
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvTotalToday.setText((total / 60) + " menit");
                });
            }
        }).start();
    }

    private void setupListeners() {
        btnStart.setOnClickListener(v -> {
            if (waitingForChoice) return;

            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });
    }

    private void startTimer() {
        saveSettings();

        if (studyDurationMillis == 0) {
            Toast.makeText(getContext(), "Atur durasi belajar dulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (timeLeftInMillis == 0) {
            if (isStudySession) {
                timeLeftInMillis = studyDurationMillis;
                totalStudyDurationMillis = studyDurationMillis;
            } else {
                timeLeftInMillis = breakDurationMillis;
            }
        }

        startCountDownTimer();
    }

    private void saveSettings() {
        int studyHour = Integer.parseInt(etStudyHour.getText().toString());
        int studyMinute = Integer.parseInt(etStudyMinute.getText().toString());
        int studySecond = Integer.parseInt(etStudySecond.getText().toString());
        studyDurationMillis = (studyHour * 3600 + studyMinute * 60 + studySecond) * 1000;

        int breakHour = Integer.parseInt(etBreakHour.getText().toString());
        int breakMinute = Integer.parseInt(etBreakMinute.getText().toString());
        int breakSecond = Integer.parseInt(etBreakSecond.getText().toString());
        breakDurationMillis = (breakHour * 3600 + breakMinute * 60 + breakSecond) * 1000;

        SharedPreferences.Editor editor = getActivity().getSharedPreferences("timer_prefs", Context.MODE_PRIVATE).edit();
        editor.putLong("study_duration", studyDurationMillis);
        editor.putLong("break_duration", breakDurationMillis);
        editor.apply();
    }

    private void startCountDownTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountdownDisplay(timeLeftInMillis);
                updateProgressBar();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timeLeftInMillis = 0;
                updateCountdownDisplay(0);

                if (isStudySession) {
                    waitingForChoice = true;
                    saveSessionLog();
                    showStudyFinishedDialog();
                } else {
                    waitingForChoice = true;
                    showBreakFinishedDialog();
                }
            }
        }.start();

        isTimerRunning = true;
        btnStart.setText("PAUSE");
        disableInputs(true);
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        btnStart.setText("MULAI BELAJAR");
        disableInputs(false);
    }

    private void showStudyFinishedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_study_finished, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        Button btnStudyAgain = dialogView.findViewById(R.id.btn_study_again);
        Button btnTakeBreak = dialogView.findViewById(R.id.btn_take_break);
        Button btnDone = dialogView.findViewById(R.id.btn_done);

        AlertDialog dialog = builder.create();

        btnStudyAgain.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            isStudySession = true;
            timeLeftInMillis = studyDurationMillis;
            totalStudyDurationMillis = studyDurationMillis;
            startTimer();
        });

        btnTakeBreak.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            isStudySession = false;
            timeLeftInMillis = breakDurationMillis;
            startTimer();
        });

        btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            resetToDefault();
            Toast.makeText(getContext(), "Sesi belajar selesai! Selamat! 🎉", Toast.LENGTH_LONG).show();
        });

        dialog.show();
    }

    private void showBreakFinishedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_break_finished, null);
        builder.setView(dialogView);
        builder.setCancelable(false);

        Button btnStudyAgain = dialogView.findViewById(R.id.btn_study_again);
        Button btnBreakAgain = dialogView.findViewById(R.id.btn_break_again);
        Button btnDone = dialogView.findViewById(R.id.btn_done);

        AlertDialog dialog = builder.create();

        btnStudyAgain.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            isStudySession = true;
            timeLeftInMillis = studyDurationMillis;
            totalStudyDurationMillis = studyDurationMillis;
            startTimer();
        });

        btnBreakAgain.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            isStudySession = false;
            timeLeftInMillis = breakDurationMillis;
            startTimer();
        });

        btnDone.setOnClickListener(v -> {
            dialog.dismiss();
            waitingForChoice = false;
            resetToDefault();
            Toast.makeText(getContext(), "Istirahat selesai! Semangat belajar! 💪", Toast.LENGTH_LONG).show();
        });

        dialog.show();
    }

    private void saveSessionLog() {
        new Thread(() -> {
            SessionLog log = new SessionLog(
                    currentUserId,
                    System.currentTimeMillis(),
                    (int)(totalStudyDurationMillis / 1000),
                    (int)(breakDurationMillis / 1000),
                    true
            );
            database.sessionLogDao().insert(log);
            if (getActivity() != null) {
                getActivity().runOnUiThread(this::loadTotalToday);
            }
        }).start();
    }

    private void updateCountdownDisplay(long millis) {
        int hours = (int) (millis / 1000) / 3600;
        int minutes = (int) ((millis / 1000) % 3600) / 60;
        int seconds = (int) (millis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
        tvCountdown.setText(timeFormatted);
    }

    private void updateProgressBar() {
        long total = isStudySession ? studyDurationMillis : breakDurationMillis;
        if (total > 0 && timeLeftInMillis >= 0 && timeLeftInMillis <= total) {
            int progress = (int) ((total - timeLeftInMillis) * 100 / total);
            progressBar.setProgress(progress);
        }
    }

    private void disableInputs(boolean disabled) {
        etStudyHour.setEnabled(!disabled);
        etStudyMinute.setEnabled(!disabled);
        etStudySecond.setEnabled(!disabled);
        etBreakHour.setEnabled(!disabled);
        etBreakMinute.setEnabled(!disabled);
        etBreakSecond.setEnabled(!disabled);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPresets();
        loadTotalToday();
    }

    // ==================== PRESET CEPAT ADAPTER ====================

    class PresetCepatAdapter extends RecyclerView.Adapter<PresetCepatAdapter.ViewHolder> {
        private List<Preset> presets;

        PresetCepatAdapter(List<Preset> presets) {
            this.presets = presets;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preset_cepat, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (presets != null && position < presets.size()) {
                Preset preset = presets.get(position);
                holder.tvName.setText(preset.getName());
                holder.tvDuration.setText((preset.getStudySeconds() / 60) + "/" + (preset.getBreakSeconds() / 60));
                holder.itemView.setOnClickListener(v -> {
                    studyDurationMillis = preset.getStudySeconds() * 1000L;
                    breakDurationMillis = preset.getBreakSeconds() * 1000L;
                    updateTimeInputs();
                    updateCountdownDisplay(studyDurationMillis);
                    Toast.makeText(getContext(), "Preset " + preset.getName() + " diterapkan", Toast.LENGTH_SHORT).show();
                });
            }
        }

        @Override
        public int getItemCount() {
            return presets == null ? 0 : presets.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDuration;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_preset_name);
                tvDuration = itemView.findViewById(R.id.tv_preset_duration);
            }
        }
    }
}