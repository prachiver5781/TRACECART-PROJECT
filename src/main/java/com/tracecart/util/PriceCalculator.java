package com.tracecart.util;

/** Small reusable calculations for cart totals and discounts. */
public class PriceCalculator {
    public double subtotal(double unitPrice, int quantity) {
        if (!Double.isFinite(unitPrice) || unitPrice < 0)
            throw new IllegalArgumentException("Unit price cannot be negative.");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        return unitPrice * quantity;
    }

    public double applyDiscount(double amount, double discountPercent) {
        if (!Double.isFinite(amount) || amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative.");
        if (discountPercent < 0 || discountPercent > 100)
            throw new IllegalArgumentException("Discount must be between 0 and 100.");
        return amount - (amount * discountPercent / 100.0);
    }
}
