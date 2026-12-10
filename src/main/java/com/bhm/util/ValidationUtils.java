package com.bhm.util;

public final class ValidationUtils {
    private ValidationUtils() {}

    public static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(fieldName + " không được để trống.");
    }

    public static void requirePositive(long value, String fieldName) {
        if (value <= 0)
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0.");
    }

    public static void requireNonNegative(long value, String fieldName) {
        if (value < 0)
            throw new IllegalArgumentException(fieldName + " không được âm.");
    }

    public static void requirePositiveInt(int value, String fieldName) {
        if (value <= 0)
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0.");
    }

    public static void validateCccd(String cccd) {
        if (cccd == null || !cccd.matches("\\d{9}|\\d{12}"))
            throw new IllegalArgumentException("CCCD/CMND phải có 9 hoặc 12 chữ số.");
    }

    public static void validatePhone(String phone) {
        if (phone != null && !phone.isBlank() && !phone.matches("0\\d{8,10}"))
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (bắt đầu bằng 0, 9-11 chữ số).");
    }

    public static void requireDateNotEmpty(String date, String fieldName) {
        if (date == null || date.isBlank())
            throw new IllegalArgumentException(fieldName + " không được để trống.");
        if (AppFormat.parseDate(date) == null)
            throw new IllegalArgumentException(fieldName + " không đúng định dạng ngày hợp lệ (dd/MM/yyyy hoặc yyyy-MM-dd).");
    }
}
