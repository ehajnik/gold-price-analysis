package gold;

public final class InputValidator {
    private InputValidator() {
    }

    public static boolean isValidDate(String date) {
        if (date == null || !date.matches("[0-9]{4}-[0-9]{2}")) {
            return false;
        }

        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));

        return year >= 1 && month >= 1 && month <= 12;
    }
}