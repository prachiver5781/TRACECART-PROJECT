package com.tracecart.util;

import java.util.Locale;
import java.util.regex.Pattern;

public class Validator {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@"
        + "[A-Za-z](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*\\.[A-Za-z]{2,63}$"
    );

    public static void positive(int number) {
        if (number <= 0) throw new IllegalArgumentException("Quantity must be positive.");
    }

    public static void price(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Price must be positive.");
        }
    }

    public static void notBlank(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Field cannot be empty.");
        }
    }

    public static void email(String value) {
        notBlank(value);
        String cleaned = value.trim();
        int at = cleaned.indexOf('@');
        if (cleaned.length() > 254 || at > 64 || !EMAIL_PATTERN.matcher(cleaned).matches()) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }

    public static String normalizeEmail(String value) {
        email(value);
        return value.trim().toLowerCase(Locale.ROOT);
    }

    // TraceCart uses the email domain to decide the account type.
    public static String roleForEmail(String email) {
        String normalized = normalizeEmail(email);
        if (normalized.endsWith("@tracecart.com")) return "ADMIN";
        if (normalized.endsWith("@gmail.com")) return "CUSTOMER";
        throw new IllegalArgumentException(
            "Use a @tracecart.com email for an admin account or a @gmail.com email for a customer account."
        );
    }
}
