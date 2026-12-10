package com.bhm.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Chuẩn định dạng dùng chung toàn hệ thống cho:
 * 1. Giá tiền (Currency): 3.500.000 đ (hiển thị) | 3.500.000 (nhập liệu)
 * 2. Ngày tháng (Date): dd/MM/yyyy (người dùng) <-> yyyy-MM-dd (CSDL SQLite)
 * 3. Ngày giờ (DateTime): dd/MM/yyyy HH:mm:ss (người dùng) <-> yyyy-MM-dd HH:mm:ss (CSDL)
 * 4. Kỳ thanh toán (Billing Month): MM/yyyy (người dùng) <-> yyyy-MM (CSDL)
 */
public final class AppFormat {
    public static final Locale LOCALE_VN = new Locale("vi", "VN");
    public static final String CURRENCY_SYMBOL = "đ";

    // Date patterns
    public static final String PATTERN_DATE_DISPLAY = "dd/MM/yyyy";
    public static final String PATTERN_DATE_ISO     = "yyyy-MM-dd";
    public static final DateTimeFormatter FMT_DATE_DISPLAY = DateTimeFormatter.ofPattern(PATTERN_DATE_DISPLAY);
    public static final DateTimeFormatter FMT_DATE_ISO     = DateTimeFormatter.ofPattern(PATTERN_DATE_ISO);

    // DateTime patterns
    public static final String PATTERN_DATETIME_DISPLAY       = "dd/MM/yyyy HH:mm:ss";
    public static final String PATTERN_DATETIME_DISPLAY_SHORT = "dd/MM/yyyy HH:mm";
    public static final String PATTERN_DATETIME_ISO           = "yyyy-MM-dd HH:mm:ss";
    public static final DateTimeFormatter FMT_DATETIME_DISPLAY       = DateTimeFormatter.ofPattern(PATTERN_DATETIME_DISPLAY);
    public static final DateTimeFormatter FMT_DATETIME_DISPLAY_SHORT = DateTimeFormatter.ofPattern(PATTERN_DATETIME_DISPLAY_SHORT);
    public static final DateTimeFormatter FMT_DATETIME_ISO           = DateTimeFormatter.ofPattern(PATTERN_DATETIME_ISO);

    // Month patterns
    public static final String PATTERN_MONTH_DISPLAY = "MM/yyyy";
    public static final String PATTERN_MONTH_ISO     = "yyyy-MM";
    public static final DateTimeFormatter FMT_MONTH_DISPLAY = DateTimeFormatter.ofPattern(PATTERN_MONTH_DISPLAY);
    public static final DateTimeFormatter FMT_MONTH_ISO     = DateTimeFormatter.ofPattern(PATTERN_MONTH_ISO);

    private AppFormat() {}

    // ==========================================
    // 1. TIỀN TỆ (CURRENCY)
    // ==========================================

    /** Format kèm đơn vị: 3.500.000 đ hoặc -200.000 đ */
    public static String formatCurrency(long amount) {
        return formatCurrencyPlain(amount) + " " + CURRENCY_SYMBOL;
    }

    /** Format không kèm đơn vị (phù hợp ô nhập text field): 3.500.000 hoặc -200.000 */
    public static String formatCurrencyPlain(long amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_VN);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(amount);
    }

    /**
     * Parse an toàn từ chuỗi nhập vào:
     * Hỗ trợ "3.500.000 đ", "3.500.000", "3,500,000", "3500000", "-200.000"
     */
    public static long parseCurrency(String text) {
        if (text == null || text.isBlank()) return 0L;
        String trimmed = text.trim();
        boolean isNegative = trimmed.startsWith("-");
        String digitsOnly = trimmed.replaceAll("[^\\d]", "");
        if (digitsOnly.isEmpty()) return 0L;
        try {
            long val = Long.parseLong(digitsOnly);
            return isNegative ? -val : val;
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    // ==========================================
    // 2. NGÀY THÁNG (DATE)
    // ==========================================

    /** Format từ chuỗi ISO (yyyy-MM-dd) sang chuỗi hiển thị chuẩn Việt Nam (dd/MM/yyyy) */
    public static String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) return "";
        LocalDate d = parseDate(isoDate);
        return d == null ? isoDate : d.format(FMT_DATE_DISPLAY);
    }

    /** Format từ LocalDate sang dd/MM/yyyy */
    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(FMT_DATE_DISPLAY);
    }

    /**
     * Chuyển chuỗi người dùng nhập (dd/MM/yyyy, d/M/yyyy, yyyy-MM-dd, dd-MM-yyyy)
     * sang chuẩn ISO yyyy-MM-dd để lưu CSDL
     */
    public static String toIsoDate(String userInputDate) {
        if (userInputDate == null || userInputDate.isBlank()) return null;
        LocalDate d = parseDate(userInputDate);
        return d == null ? null : d.format(FMT_DATE_ISO);
    }

    /** Parse linh hoạt các định dạng ngày thường gặp */
    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) return null;
        String s = text.trim();
        // 1. Thử theo dd/MM/yyyy
        try { return LocalDate.parse(s, FMT_DATE_DISPLAY); } catch (Exception ignored) {}
        // 2. Thử theo ISO yyyy-MM-dd
        try { return LocalDate.parse(s, FMT_DATE_ISO); } catch (Exception ignored) {}
        // 3. Thử theo dd-MM-yyyy
        try { return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd-MM-yyyy")); } catch (Exception ignored) {}
        // 4. Thử theo d/M/yyyy (ví dụ 1/5/2026)
        try { return LocalDate.parse(s, DateTimeFormatter.ofPattern("d/M/yyyy")); } catch (Exception ignored) {}
        return null;
    }

    public static boolean isValidDate(String text) {
        return parseDate(text) != null;
    }

    public static String todayDisplay() {
        return LocalDate.now().format(FMT_DATE_DISPLAY);
    }

    public static String todayIso() {
        return LocalDate.now().format(FMT_DATE_ISO);
    }

    // ==========================================
    // 3. NGÀY THÁNG GIỜ (DATETIME)
    // ==========================================

    /** Format chuỗi thời gian sang dd/MM/yyyy HH:mm:ss */
    public static String formatDateTime(String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isBlank()) return "";
        LocalDateTime dt = parseDateTime(isoDateTime);
        if (dt != null) return dt.format(FMT_DATETIME_DISPLAY);
        // Fallback: nếu chuỗi chỉ có ngày
        LocalDate d = parseDate(isoDateTime);
        if (d != null) return d.format(FMT_DATE_DISPLAY);
        return isoDateTime;
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "" : dt.format(FMT_DATETIME_DISPLAY);
    }

    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) return null;
        String s = text.trim();
        try { return LocalDateTime.parse(s, FMT_DATETIME_DISPLAY); } catch (Exception ignored) {}
        try { return LocalDateTime.parse(s, FMT_DATETIME_ISO); } catch (Exception ignored) {}
        try { return LocalDateTime.parse(s, FMT_DATETIME_DISPLAY_SHORT); } catch (Exception ignored) {}
        try { return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME); } catch (Exception ignored) {}
        return null;
    }

    public static String toIsoDateTime(String userInputDateTime) {
        if (userInputDateTime == null || userInputDateTime.isBlank()) return null;
        LocalDateTime dt = parseDateTime(userInputDateTime);
        return dt == null ? null : dt.format(FMT_DATETIME_ISO);
    }

    public static String nowDateTimeDisplay() {
        return LocalDateTime.now().format(FMT_DATETIME_DISPLAY);
    }

    public static String nowDateTimeIso() {
        return LocalDateTime.now().format(FMT_DATETIME_ISO);
    }

    // ==========================================
    // 4. KỲ THANH TOÁN (MONTH)
    // ==========================================

    public static String formatMonth(String isoMonth) {
        if (isoMonth == null || isoMonth.isBlank()) return "";
        try {
            YearMonth ym = YearMonth.parse(isoMonth.trim(), FMT_MONTH_ISO);
            return ym.format(FMT_MONTH_DISPLAY);
        } catch (Exception e) {
            return isoMonth;
        }
    }

    public static String currentMonthIso() {
        return YearMonth.now().format(FMT_MONTH_ISO);
    }

    public static String currentMonthDisplay() {
        return YearMonth.now().format(FMT_MONTH_DISPLAY);
    }
}
