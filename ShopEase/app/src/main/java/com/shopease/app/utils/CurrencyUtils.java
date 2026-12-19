package com.shopease.app.utils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class CurrencyUtils {
    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private CurrencyUtils() {}

    public static String formatINR(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(INDIA_LOCALE);
        formatter.setMaximumFractionDigits(0);
        formatter.setMinimumFractionDigits(0);
        return "₹" + formatter.format(Math.round(amount));
    }

    public static String formatDate(long millis) {
        if (millis <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH);
        return sdf.format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        if (millis <= 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
        return sdf.format(new Date(millis));
    }
}
