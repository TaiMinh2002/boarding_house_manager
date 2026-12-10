package com.bhm.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtils {
    public static final String ISO_DATE  = AppFormat.PATTERN_DATE_ISO;
    public static final String ISO_MONTH = AppFormat.PATTERN_MONTH_ISO;
    public static final DateTimeFormatter FMT_DATE    = AppFormat.FMT_DATE_ISO;
    public static final DateTimeFormatter FMT_MONTH   = AppFormat.FMT_MONTH_ISO;
    public static final DateTimeFormatter FMT_DISPLAY = AppFormat.FMT_DATE_DISPLAY;

    private DateUtils() {}

    public static String today() {
        return AppFormat.todayIso();
    }

    public static String todayDisplay() {
        return AppFormat.formatDate(LocalDate.now());
    }

    public static String currentMonth() {
        return AppFormat.currentMonthIso();
    }

    public static String previousMonth() {
        return java.time.YearMonth.now().minusMonths(1).format(FMT_MONTH);
    }

    public static LocalDate toLocalDate(String iso) {
        return AppFormat.parseDate(iso);
    }

    public static String formatDisplay(String isoDate) {
        return AppFormat.formatDate(isoDate);
    }

    public static String formatDateTime(String isoDateTime) {
        return AppFormat.formatDateTime(isoDateTime);
    }

    public static String fromDisplay(String display) {
        String iso = AppFormat.toIsoDate(display);
        return iso != null ? iso : display;
    }

    public static long daysBetween(String start, String end) {
        try {
            LocalDate s = toLocalDate(start);
            LocalDate e = toLocalDate(end);
            if (s == null || e == null) return 0;
            return java.time.temporal.ChronoUnit.DAYS.between(s, e);
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isExpiringSoon(String endDate, int days) {
        LocalDate d = toLocalDate(endDate);
        if (d == null) return false;
        LocalDate now = LocalDate.now();
        return !d.isBefore(now) && d.isBefore(now.plusDays(days + 1));
    }
}
