package com.bhm.util;

public final class CurrencyUtils {
    private CurrencyUtils() {}

    /** Format: 3.500.000 đ */
    public static String format(long amount) {
        return AppFormat.formatCurrency(amount);
    }

    /** Parse "3.500.000 đ" or "3500000" -> long */
    public static long parse(String text) {
        return AppFormat.parseCurrency(text);
    }

    /** Format without unit symbol: 3.500.000 */
    public static String formatPlain(long amount) {
        return AppFormat.formatCurrencyPlain(amount);
    }
}
