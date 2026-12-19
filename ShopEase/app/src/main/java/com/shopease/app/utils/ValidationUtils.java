package com.shopease.app.utils;

import android.util.Patterns;

public final class ValidationUtils {
    private ValidationUtils() {}

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.trim().length() >= 6;
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        String digits = phone.replaceAll("[^0-9]", "");
        return digits.length() == 10;
    }

    public static boolean isValidPincode(String pincode) {
        return pincode != null && pincode.trim().matches("^[1-9][0-9]{5}$");
    }

    public static boolean isValidUpi(String upiId) {
        return upiId != null && upiId.trim().matches("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$");
    }

    public static boolean isValidCardNumber(String number) {
        if (number == null) return false;
        String digits = number.replaceAll("\\s+", "");
        return digits.matches("^\\d{16}$");
    }

    public static boolean isValidExpiry(String expiry) {
        return expiry != null && expiry.trim().matches("^(0[1-9]|1[0-2])/\\d{2}$");
    }

    public static boolean isValidCvv(String cvv) {
        return cvv != null && cvv.trim().matches("^\\d{3,4}$");
    }

    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }
}
