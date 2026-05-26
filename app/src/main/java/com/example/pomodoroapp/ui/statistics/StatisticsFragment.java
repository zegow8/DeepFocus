package com.example.pomodoroapp.ui.statistics;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.SessionLog;
import com.example.pomodoroapp.utils.TimeUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatisticsFragment extends Fragment {

    private TextView tvTotalToday, tvTotalWeek, tvTotalMonth;
    private TextView tvTotalSessions, tvAverageDuration, tvStreak;
    private RecyclerView rvChart;

    private AppDatabase database;
    private int currentUserId;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData();
        loadStatistics();
    }

    private void initViews(View view) {
        tvTotalToday = view.findViewById(R.id.tv_total_today_value);
        tvTotalWeek = view.findViewById(R.id.tv_total_week_value);
        tvTotalMonth = view.findViewById(R.id.tv_total_month_value);
        tvTotalSessions = view.findViewById(R.id.tv_total_sessions_value);
        tvAverageDuration = view.findViewById(R.id.tv_average_duration_value);
        tvStreak = view.findViewById(R.id.tv_streak_value);
        rvChart = view.findViewById(R.id.rv_chart);
        rvChart.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadUserData() {
        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        database = AppDatabase.getInstance(getContext());
    }

    private void loadStatistics() {
        executorService.execute(() -> {
            long now = System.currentTimeMillis();

            // Hari ini
            long startOfDay = TimeUtils.getStartOfDay(now);
            long endOfDay = TimeUtils.getEndOfDay(now);
            int todaySeconds = getTotalStudySeconds(startOfDay, endOfDay);

            // Minggu ini
            long startOfWeek = getStartOfWeek(now);
            long endOfWeek = getEndOfWeek(now);
            int weekSeconds = getTotalStudySeconds(startOfWeek, endOfWeek);

            // Bulan ini
            long startOfMonth = getStartOfMonth(now);
            long endOfMonth = getEndOfMonth(now);
            int monthSeconds = getTotalStudySeconds(startOfMonth, endOfMonth);

            // Total sesi
            int totalSessions = getTotalSessions();

            // Rata-rata durasi
            int averageSeconds = getAverageDuration();

            // Streak (hari berturut-turut belajar)
            int streak = calculateStreak();

            // Data untuk grafik (7 hari terakhir)
            List<ChartData> chartData = getWeeklyChartData();

            mainHandler.post(() -> {
                tvTotalToday.setText(formatDuration(todaySeconds));
                tvTotalWeek.setText(formatDuration(weekSeconds));
                tvTotalMonth.setText(formatDuration(monthSeconds));
                tvTotalSessions.setText(String.valueOf(totalSessions));
                tvAverageDuration.setText(formatDuration(averageSeconds));
                tvStreak.setText(streak + " hari");

                ChartAdapter adapter = new ChartAdapter(chartData);
                rvChart.setAdapter(adapter);
            });
        });
    }

    private int getTotalStudySeconds(long startTime, long endTime) {
        Integer seconds = database.sessionLogDao().getTotalStudySeconds(currentUserId, startTime, endTime);
        return seconds != null ? seconds : 0;
    }

    private int getTotalSessions() {
        List<SessionLog> logs = database.sessionLogDao().getSessionsBetween(currentUserId, 0, System.currentTimeMillis());
        return logs != null ? logs.size() : 0;
    }

    private int getAverageDuration() {
        Double avg = database.sessionLogDao().getAverageStudySeconds(currentUserId, 0, System.currentTimeMillis());
        return avg != null ? avg.intValue() : 0;
    }

    private int calculateStreak() {
        int streak = 0;
        Calendar calendar = Calendar.getInstance();

        for (int i = 0; i < 30; i++) {
            long startOfDay = TimeUtils.getStartOfDay(calendar.getTimeInMillis());
            long endOfDay = TimeUtils.getEndOfDay(calendar.getTimeInMillis());
            int seconds = getTotalStudySeconds(startOfDay, endOfDay);

            if (seconds > 0) {
                streak++;
                calendar.add(Calendar.DAY_OF_YEAR, -1);
            } else {
                break;
            }
        }
        return streak;
    }

    private List<ChartData> getWeeklyChartData() {
        List<ChartData> data = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());

        for (int i = 6; i >= 0; i--) {
            Calendar day = (Calendar) calendar.clone();
            day.add(Calendar.DAY_OF_YEAR, -i);
            long startOfDay = TimeUtils.getStartOfDay(day.getTimeInMillis());
            long endOfDay = TimeUtils.getEndOfDay(day.getTimeInMillis());
            int seconds = getTotalStudySeconds(startOfDay, endOfDay);

            String dayName = dayFormat.format(day.getTime());
            data.add(new ChartData(dayName, seconds / 60)); // dalam menit
        }
        return data;
    }

    private long getStartOfWeek(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long getEndOfWeek(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek() + 6);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    private long getStartOfMonth(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long getEndOfMonth(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    private String formatDuration(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;

        if (hours > 0) {
            return hours + " jam " + minutes + " menit";
        } else if (minutes > 0) {
            return minutes + " menit " + secs + " detik";
        } else {
            return secs + " detik";
        }
    }

    // Data class untuk chart
    static class ChartData {
        String day;
        int minutes;
        ChartData(String day, int minutes) {
            this.day = day;
            this.minutes = minutes;
        }
    }

    // Adapter untuk grafik bar
    class ChartAdapter extends RecyclerView.Adapter<ChartAdapter.ViewHolder> {
        private List<ChartData> data;

        ChartAdapter(List<ChartData> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chart_bar, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ChartData item = data.get(position);
            holder.tvDay.setText(item.day);

            // Tinggi bar berdasarkan menit (maks 120 menit = 2 jam)
            int maxHeight = 150; // dp
            int height = Math.min(item.minutes * maxHeight / 120, maxHeight);
            ViewGroup.LayoutParams params = holder.vBar.getLayoutParams();
            params.height = Math.max(dpToPx(height), dpToPx(4));
            holder.vBar.setLayoutParams(params);

            holder.tvMinutes.setText(item.minutes + "m");

            // Warna berdasarkan tinggi
            if (item.minutes >= 120) {
                holder.vBar.setBackgroundColor(getResources().getColor(R.color.accent));
            } else if (item.minutes >= 60) {
                holder.vBar.setBackgroundColor(getResources().getColor(R.color.primary));
            } else {
                holder.vBar.setBackgroundColor(getResources().getColor(R.color.text_secondary));
            }
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvDay, tvMinutes;
            View vBar;
            ViewHolder(View itemView) {
                super(itemView);
                tvDay = itemView.findViewById(R.id.tv_chart_day);
                tvMinutes = itemView.findViewById(R.id.tv_chart_minutes);
                vBar = itemView.findViewById(R.id.v_chart_bar);
            }
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}