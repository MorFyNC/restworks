package com.example.restworks.utils;

import java.text.DecimalFormat;

public class NumberUtils {
    private static final DecimalFormat currencyFormat =
            new DecimalFormat("#,##0.00");

    public static String formatCurrency(double amount) {
        return currencyFormat.format(amount) + " руб.";
    }

    public static double parseCurrency(String value) {
        try {
            return Double.parseDouble(value.replace(" руб.", "")
                    .replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}