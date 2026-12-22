package gold;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ConsoleStyle {

    private static final boolean USE_COLOR = true;

    private static final String RESET = "\033[0m";
    private static final String GOLD = "\033[38;5;220m";
    private static final String GREEN = "\033[38;5;82m";
    private static final String RED = "\033[38;5;203m";
    private static final String BOLD = "\033[1m";

    private static final int LABEL_WIDTH = 27;
    private static final int VALUE_WIDTH = 24;
    private static final int WIDTH = LABEL_WIDTH + 1 + VALUE_WIDTH;
    private static final int MENU_WIDTH = WIDTH - 2;

    private static final DateTimeFormatter QUOTE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss 'UTC'", Locale.US).withZone(ZoneOffset.UTC);

    private ConsoleStyle() {
    }

    private static String color(String text, String style) {
        return USE_COLOR && !style.isEmpty() ? style + text + RESET : text;
    }

    private static void printBorder(String left, String middle, String right) {
        System.out.println(color(left + middle.repeat(MENU_WIDTH) + right, GOLD));
    }

    private static void printCentered(String text) {
        int left = (MENU_WIDTH - text.length()) / 2;
        int right = MENU_WIDTH - text.length() - left;

        System.out.println(
                color("║", GOLD) + " ".repeat(left)
                        + color(text, GOLD + BOLD) + " ".repeat(right) + color("║", GOLD)
        );
    }

    private static void printMenuItem(int number, String label) {
        String option = String.format("  %d. ", number);
        int remaining = MENU_WIDTH - option.length() - label.length();

        System.out.println(
                color("║", GOLD) + color(option, GOLD) + label + " ".repeat(remaining) + color("║", GOLD)
        );
    }

    public static void printMainMenu(boolean useMarketPrice) {
        System.out.println();

        printBorder("╔", "═", "╗");
        printCentered("GOLD PRICE ANALYZER");
        printBorder("╠", "═", "╣");

        printMenuItem(1, "Monthly prices");
        printMenuItem(2, "Annual statistics");
        printMenuItem(3, "Historical maximum and minimum");
        printMenuItem(4, "Annual maximum and minimum");
        printMenuItem(5, "Current gold price");
        printMenuItem(6, "Investment valuation");
        printMenuItem(7, "Dataset information");

        String source = useMarketPrice ? "Market" : "Historical";
        printMenuItem(8, "Switch price source (" + source + ")");

        printBorder("╠", "═", "╣");
        printMenuItem(0, "Exit");
        printBorder("╚", "═", "╝");
    }

    public static void printPrompt(String prompt) {
        System.out.print(color(prompt, GOLD));
    }

    public static void printError(String message) {
        System.out.println(color("Error: " + message, RED));
    }

    public static void printWarning(String message) {
        System.out.println(color("Warning: " + message, GOLD));
    }

    private static void printSeparator() {
        System.out.println(color("─".repeat(WIDTH), GOLD));
    }

    public static void printHeading(String heading) {
        System.out.println();
        System.out.println(color(heading, GOLD + BOLD));
        printSeparator();
    }

    public static void printPrices(String heading, GoldPrice[] prices) {
        printHeading(heading);

        printRow("Date", "Price (USD/oz)", BOLD, BOLD);
        printSeparator();

        for (GoldPrice price : prices) {
            printRow(price.getDate(), formatMoney(price.getPrice()), "", "");
        }

        printSeparator();
        printField("Observations", prices.length);
    }

    public static void printStatistics(int year, int months, double average, double median) {
        printHeading("Annual statistics: " + year);

        printField("Available months", months + "/12");
        printMoney("Average (USD/oz)", average);
        printMoney("Median (USD/oz)", median);

        if (months < 12) {
            printWarning("Incomplete annual dataset.");
        }
    }

    public static void printQuote(GoldPriceService.Quote quote) {
        printHeading("Gold price");

        printMoney("Price (USD/oz)", quote.getPrice());
        printField("Date", formatQuoteDate(quote));
        printField("Source", quote.isMarketQuote() ? "Market quote" : "Historical price");

        if (!quote.isMarketQuote()) {
            printWarning("Using a historical monthly price.");
        }
    }

    public static void printValuation(
            String date, double ounces, double purchaseValue, double currentValue,
            double profit, double percentage, GoldPriceService.Quote quote
    ) {
        printHeading("Investment valuation");

        printField("Purchase month", date);
        printField("Amount", String.format(Locale.US, "%,.4f oz", ounces));
        printMoney("Estimated purchase value", purchaseValue);
        printMoney("Estimated current value", currentValue);

        printSeparator();

        printProfit(profit);
        printReturn(percentage);

        printSeparator();

        printField("Price date", formatQuoteDate(quote));
        printField("Price source", quote.isMarketQuote() ? "Market quote" : "Historical price");

        if (!quote.isMarketQuote()) {
            printWarning("Valuation uses a historical price.");
        }
    }

    public static void printDatasetInformation(int size, GoldPrice earliest, GoldPrice latest) {
        printHeading("Dataset information");

        printField("Observations", String.format(Locale.US, "%,d", size));
        printField("Earliest date", earliest.getDate());
        printField("Latest date", latest.getDate());
        printMoney("Earliest price (USD/oz)", earliest.getPrice());
        printMoney("Latest price (USD/oz)", latest.getPrice());
    }

    public static void printSettings(boolean useMarketPrice) {
        printHeading("Settings");

        printField("Price mode", useMarketPrice ? "Market" : "Historical", useMarketPrice ? GREEN : GOLD);

        if (useMarketPrice) {
            System.out.println("Market price with historical fallback.");
        } else {
            System.out.println("Historical dataset prices only.");
        }
    }

    private static void printRow(String left, Object right, String leftStyle, String rightStyle) {
        String formattedLeft = String.format(Locale.US, "%-" + LABEL_WIDTH + "s", left);
        String formattedRight = String.format(Locale.US, "%" + VALUE_WIDTH + "s", right);

        System.out.println(color(formattedLeft, leftStyle) + " " + color(formattedRight, rightStyle));
    }

    private static String formatMoney(double value) {
        return String.format(Locale.US, "$%,.2f", value);
    }

    private static void printField(String label, Object value) {
        printField(label, value, "");
    }

    private static void printField(String label, Object value, String style) {
        printRow(label + ":", value, "", style);
    }

    private static void printMoney(String label, double value) {
        printField(label, formatMoney(value));
    }

    private static String valueColor(double value) {
        if (value > 0) {
            return GREEN;
        }

        if (value < 0) {
            return RED;
        }

        return "";
    }

    private static void printProfit(double profit) {
        String sign = profit < 0 ? "-" : "+";
        printField("Profit / loss", sign + formatMoney(Math.abs(profit)), valueColor(profit));
    }

    private static void printReturn(double percentage) {
        printField("Return", String.format(Locale.US, "%+.2f%%", percentage), valueColor(percentage));
    }

    private static String formatQuoteDate(GoldPriceService.Quote quote) {
        if (!quote.isMarketQuote()) {
            return quote.getDate();
        }

        return QUOTE_DATE_FORMAT.format(Instant.parse(quote.getDate()));
    }
}
