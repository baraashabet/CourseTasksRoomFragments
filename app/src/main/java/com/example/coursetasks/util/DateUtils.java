package com.example.coursetasks.util;

import java.util.Calendar;
import java.util.Locale;

public final class DateUtils {
    private DateUtils() {
    }

    public static String todayIso() {
        Calendar calendar = Calendar.getInstance();
        return toIso(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    public static String toIso(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }

    public static int yearFromIso(String isoDate) {
        if (isBlank(isoDate)) {
            return Calendar.getInstance().get(Calendar.YEAR);
        }
        return Integer.parseInt(isoDate.substring(0, 4));
    }

    public static int monthFromIso(String isoDate) {
        if (isBlank(isoDate)) {
            return Calendar.getInstance().get(Calendar.MONTH);
        }
        return Integer.parseInt(isoDate.substring(5, 7)) - 1;
    }

    public static int dayFromIso(String isoDate) {
        if (isBlank(isoDate)) {
            return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        }
        return Integer.parseInt(isoDate.substring(8, 10));
    }

    public static String displayDueDate(String isoDate) {
        if (isBlank(isoDate)) {
            return "بدون موعد";
        }
        return isoDate;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
