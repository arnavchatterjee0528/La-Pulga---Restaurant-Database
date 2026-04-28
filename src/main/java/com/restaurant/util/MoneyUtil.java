package com.restaurant.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Formats amounts stored in the database as Indian Rupees (no currency conversion). */
public final class MoneyUtil {

    private MoneyUtil() {}

    public static String plainInr(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String formatInr(BigDecimal amount) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(rounded);
    }
}
