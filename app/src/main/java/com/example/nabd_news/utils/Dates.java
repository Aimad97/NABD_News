package com.example.nabd_news.utils;

import android.content.Context;

import com.example.nabd_news.R;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Turns the API's dates ("2026-12-24 14:51:32" or "2026-12-24") into readable text. */
public final class Dates {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH);

    private Dates() {}

    /** "Il y a 3 h", then the date after a week. */
    public static String relative(Context context, String raw, LocalDateTime now) {
        LocalDateTime date = parse(raw);
        if (date == null) return raw == null ? "" : raw;
        long minutes = Duration.between(date, now).toMinutes();
        if (minutes < 1) return context.getString(R.string.time_now);
        if (minutes < 60) return context.getString(R.string.time_minutes, minutes);
        if (minutes < 24 * 60) return context.getString(R.string.time_hours, minutes / 60);
        if (minutes < 7 * 24 * 60) return context.getString(R.string.time_days, minutes / (24 * 60));
        return SHORT.format(date);
    }

    /** "24 déc. 2026". A text that is not a date is returned as it is. */
    public static String day(String raw) {
        LocalDateTime date = parse(raw);
        if (date == null) return raw == null ? "" : raw;
        return SHORT.format(date);
    }

    private static LocalDateTime parse(String raw) {
        if (raw == null || raw.length() < 10) return null;
        try {
            if (raw.length() < 19) return LocalDate.parse(raw.substring(0, 10)).atStartOfDay();
            return LocalDateTime.parse(raw.substring(0, 19).replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
