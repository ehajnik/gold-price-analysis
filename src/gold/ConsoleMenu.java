package gold;

import java.util.NoSuchElementException;
import java.util.Scanner;

public final class ConsoleMenu {

    private final GoldDataset dataset;
    private final Scanner scanner;
    private boolean useMarketPrice = true;

    public ConsoleMenu(GoldDataset dataset) {
        this.dataset = dataset;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            ConsoleStyle.printMainMenu(useMarketPrice);

            try {
                String input = readInput("Select an option: ");

                if (!InputValidator.isValidMenuOption(input, 0, 8)) {
                    ConsoleStyle.printError("Invalid menu option.");
                    continue;
                }

                switch (Integer.parseInt(input)) {
                    case 1 -> showMonthlyPrices();
                    case 2 -> showAnnualStatistics();
                    case 3 -> showHistoricalExtremes();
                    case 4 -> showAnnualExtremes();
                    case 5 -> showCurrentPrice();
                    case 6 -> showInvestmentValuation();
                    case 7 -> showDatasetInformation();
                    case 8 -> togglePriceSource();
                    case 0 -> {
                        return;
                    }
                }

            } catch (IllegalArgumentException | ArithmeticException e) {
                ConsoleStyle.printError(e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private String readInput(String prompt) {
        ConsoleStyle.printPrompt(prompt);
        return scanner.nextLine().trim();
    }

    private int readYear() {
        String input = readInput("Enter year: ");

        if (!InputValidator.isValidYear(input)) {
            throw new IllegalArgumentException("Invalid year.");
        }

        int year = Integer.parseInt(input);

        if (dataset.getPricesByYear(year).length == 0) {
            throw new IllegalArgumentException("No data for this year.");
        }

        return year;
    }

    private void showMonthlyPrices() {
        int year = readYear();

        ConsoleStyle.printPrices(
                "Monthly prices for " + year,
                dataset.getPricesByYear(year)
        );
    }

    private void showAnnualStatistics() {
        int year = readYear();

        ConsoleStyle.printStatistics(
                year,
                dataset.getPricesByYear(year).length,
                dataset.getAverage(year),
                dataset.getMedian(year)
        );
    }

    private void showHistoricalExtremes() {
        ConsoleStyle.printPrices(
                "Historical maximum",
                dataset.getMaximums()
        );

        ConsoleStyle.printPrices(
                "Historical minimum",
                dataset.getMinimums()
        );
    }

    private void showAnnualExtremes() {
        int year = readYear();

        ConsoleStyle.printPrices(
                "Maximum for " + year,
                dataset.getMaximums(year)
        );

        ConsoleStyle.printPrices(
                "Minimum for " + year,
                dataset.getMinimums(year)
        );
    }

    private void showCurrentPrice() {
        GoldPriceService.Quote quote = GoldPriceService.getLatestQuote(dataset, useMarketPrice);

        ConsoleStyle.printQuote(quote);
    }

    private void showInvestmentValuation() {
        String date = readInput("Purchase date (YYYY-MM): ");

        if (!InputValidator.isValidPurchaseDate(date)) {
            throw new IllegalArgumentException("Invalid purchase date.");
        }

        if (dataset.findPrice(date) == null) {
            throw new IllegalArgumentException(
                    "No historical price for this date."
            );
        }

        String amount = readInput("Amount in troy ounces: ");

        if (!InputValidator.isValidAmount(amount)) {
            throw new IllegalArgumentException("Invalid amount.");
        }

        double ounces = Double.parseDouble(amount);

        GoldPriceService.Quote quote =
                GoldPriceService.getLatestQuote(dataset, useMarketPrice);

        double price = quote.getPrice();

        ConsoleStyle.printValuation(
                date,
                ounces,
                dataset.calculatePurchaseValue(date, ounces),
                dataset.calculateCurrentValue(ounces, price),
                dataset.calculateProfit(date, ounces, price),
                dataset.calculateReturn(date, price),
                quote
        );
    }

    private void showDatasetInformation() {
        ConsoleStyle.printDatasetInformation(
                dataset.getSize(),
                dataset.getEarliestPrice(),
                dataset.getLatestPrice()
        );
    }

    private void togglePriceSource() {
        useMarketPrice = !useMarketPrice;
        ConsoleStyle.printSettings(useMarketPrice);
    }
}