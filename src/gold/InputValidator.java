package gold;

import java.time.YearMonth;

public final class InputValidator {
    private InputValidator() {
    }

    public static boolean isValidDate(String date) {
        if (date == null || !date.matches("[0-9]{4}-[0-9]{2}")) {
            return false;
        }

        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));

        return isValidYear(year) && month >= 1 && month <= 12;
    }

    public static boolean isValidPurchaseDate(String date) {
        if (!isValidDate(date)) {
            return false;
        }

        return !YearMonth.parse(date).isAfter(YearMonth.now());
    }

    public static boolean isValidYear(int year) {
        return year >= 1 && year <= 9999;
    }

    public static boolean isValidYear(String year) {
        if (year == null) {
            return false;
        }

        try {
            return isValidYear(Integer.parseInt(year.trim()));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    public static boolean isValidAmount(String amount) {
        if (amount == null) {
            return false;
        }

        String value = amount.trim();

        if (!value.matches("[0-9]+(\\.[0-9]+)?")) {
            return false;
        }

        try {
            return isValidAmount(Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidMenuOption(String option, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Minimum cannot exceed maximum.");
        }

        if (option == null) {
            return false;
        }

        try {
            int value = Integer.parseInt(option.trim());
            return value >= min && value <= max;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}