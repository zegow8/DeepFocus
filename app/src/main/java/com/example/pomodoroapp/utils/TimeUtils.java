package com.example.pomodoroapp.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimeUtils {

    // Konversi detik ke HH:MM:SS
    public static String secondsToHms(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, secs);
    }

    // Konversi HH:MM:SS ke detik
    public static int hmsToSeconds(String hms) {
        String[] parts = hms.split(":");
        if (parts.length == 3) {
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            int seconds = Integer.parseInt(parts[2]);
            return hours * 3600 + minutes * 60 + seconds;
        }
        return 0;
    }

    // Format durasi readble (1 jam 30 menit 15 detik)
    public static String formatDurationReadable(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append(" jam ");
        if (minutes > 0) sb.append(minutes).append(" menit ");
        if (secs > 0 || (hours == 0 && minutes == 0)) sb.append(secs).append(" detik");

        return sb.toString().trim();
    }

    // Format timestamp ke tanggal
    public static String timestampToDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    // Format timestamp ke hari (Senin, Selasa, dll)
    public static String timestampToDay(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    // Dapatkan timestamp awal hari
    public static long getStartOfDay(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String dateStr = sdf.format(new Date(timestamp));
        try {
            return sdf.parse(dateStr).getTime();
        } catch (Exception e) {
            return timestamp;
        }
    }

    // Dapatkan timestamp akhir hari
    public static long getEndOfDay(long timestamp) {
        return getStartOfDay(timestamp) + TimeUnit.DAYS.toMillis(1) - 1;
    }
}