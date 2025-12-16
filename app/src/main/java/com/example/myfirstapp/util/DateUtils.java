package com.example.myfirstapp.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for date and time formatting
 */
public class DateUtils {

    // Date formats
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MMM d, yyyy", Locale.US);
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("h:mm a", Locale.US);
    private static final SimpleDateFormat DATE_KEY_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US);

    /**
     * Format duration in milliseconds to "MM:SS" or "HH:MM:SS"
     */
    public static String formatDuration(long millis) {
        if (millis < 0) millis = 0;

        long hours = TimeUnit.MILLISECONDS.toHours(millis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format(Locale.US, "%02d:%02d", minutes, seconds);
        }
    }

    /**
     * Format timestamp to date string (e.g., "Dec 16, 2025")
     */
    public static String formatDate(long millis) {
        return DATE_FORMAT.format(new Date(millis));
    }

    /**
     * Format timestamp to time string (e.g., "2:30 PM")
     */
    public static String formatTime(long millis) {
        return TIME_FORMAT.format(new Date(millis));
    }

    /**
     * Format timestamp to date and time (e.g., "Dec 16, 2025 2:30 PM")
     */
    public static String formatDateTime(long millis) {
        return DATETIME_FORMAT.format(new Date(millis));
    }

    /**
     * Get date key in yyyy-MM-dd format for storage
     */
    public static String getDateKey(long millis) {
        return DATE_KEY_FORMAT.format(new Date(millis));
    }

    /**
     * Get current date key
     */
    public static String getCurrentDateKey() {
        return getDateKey(System.currentTimeMillis());
    }

    /**
     * Get start of day (midnight) for a given timestamp
     */
    public static long getStartOfDay(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Get end of day (11:59:59.999 PM) for a given timestamp
     */
    public static long getEndOfDay(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    /**
     * Check if two timestamps are on the same day
     */
    public static boolean isSameDay(long millis1, long millis2) {
        return getDateKey(millis1).equals(getDateKey(millis2));
    }

    /**
     * Get relative date string (e.g., "Today", "Yesterday", or "Dec 14")
     */
    public static String getRelativeDateString(long millis) {
        long now = System.currentTimeMillis();

        if (isSameDay(millis, now)) {
            return "Today";
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(millis, cal.getTimeInMillis())) {
            return "Yesterday";
        }

        return formatDate(millis);
    }

    /**
     * Get week start (Monday) for a given timestamp
     */
    public static long getStartOfWeek(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        return getStartOfDay(cal.getTimeInMillis());
    }

    /**
     * Get week end (Sunday) for a given timestamp
     */
    public static long getEndOfWeek(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        return getEndOfDay(cal.getTimeInMillis());
    }
}
