package com.shopease.admin.utils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class CurrencyUtils {
    private static final Locale IN = new Locale("en", "IN");
    private CurrencyUtils() {}

    public static String inr(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(IN);
        nf.setMaximumFractionDigits(0);
        return "₹" + nf.format(Math.round(amount));
    }

    public static String date(long ms) {
        return new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(new Date(ms));
    }
}
