package gold;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;

public final class GoldDataset {
    private final GoldPrice[] prices;

    public GoldDataset(GoldPrice[] prices) {
        if (prices == null || prices.length == 0) {
            throw new IllegalArgumentException("Dataset cannot be empty.");
        }

        this.prices = Arrays.copyOf(prices, prices.length);

        HashSet<String> dates = new HashSet<>();

        for (GoldPrice price : this.prices) {
            if (price == null) {
                throw new IllegalArgumentException("Dataset contains a null entry.");
            }

            if (!dates.add(price.getDate())) {
                throw new IllegalArgumentException("Duplicate date: " + price.getDate());
            }
        }

        Arrays.sort(this.prices, (a, b) -> a.getDate().compareTo(b.getDate()));
    }

    public GoldPrice[] getPrices() {
        return Arrays.copyOf(prices, prices.length);
    }

    public int getSize() {
        return prices.length;
    }

    public GoldPrice getPrice(int index) {
        return prices[index];
    }

    public GoldPrice[] getPricesByYear(int year) {
        if (!InputValidator.isValidYear(year)) {
            throw new IllegalArgumentException("Invalid year: " + year);
        }

        ArrayList<GoldPrice> result = new ArrayList<>();

        for (GoldPrice price : prices) {
            if (price.getYear() == year) {
                result.add(price);
            }
        }

        return result.toArray(new GoldPrice[0]);
    }

    private GoldPrice[] requirePricesByYear(int year) {
        GoldPrice[] selected = getPricesByYear(year);

        if (selected.length == 0) {
            throw new IllegalArgumentException("No data for year: " + year);
        }

        return selected;
    }

    public boolean isCompleteYear(int year) {
        return getPricesByYear(year).length == 12;
    }

    public double getAverage(int year) {
        GoldPrice[] selected = requirePricesByYear(year);
        double average = 0;

        for (int i = 0; i < selected.length; i++) {
            average += (selected[i].getPrice() - average) / (i + 1);
        }

        return average;
    }

    public double getMedian(int year) {
        GoldPrice[] selected = requirePricesByYear(year);
        double[] values = new double[selected.length];

        for (int i = 0; i < selected.length; i++) {
            values[i] = selected[i].getPrice();
        }

        Arrays.sort(values);

        int middle = values.length / 2;

        if (values.length % 2 == 0) {
            double lower = values[middle - 1];
            double upper = values[middle];

            return lower + (upper - lower) / 2;
        }

        return values[middle];
    }

    private static GoldPrice[] findMatchingPrices(GoldPrice[] entries, double value) {
        ArrayList<GoldPrice> result = new ArrayList<>();

        for (GoldPrice price : entries) {
            if (Double.compare(price.getPrice(), value) == 0) {
                result.add(price);
            }
        }

        return result.toArray(new GoldPrice[0]);
    }

    private static GoldPrice findMaximum(GoldPrice[] entries) {
        GoldPrice maximum = entries[0];

        for (int i = 1; i < entries.length; i++) {
            if (entries[i].getPrice() > maximum.getPrice()) {
                maximum = entries[i];
            }
        }

        return maximum;
    }

    public GoldPrice getMaximum() {
        return findMaximum(prices);
    }

    public GoldPrice getMaximum(int year) {
        return findMaximum(requirePricesByYear(year));
    }

    public GoldPrice[] getMaximums() {
        return findMatchingPrices(prices, getMaximum().getPrice());
    }

    public GoldPrice[] getMaximums(int year) {
        GoldPrice[] selected = requirePricesByYear(year);
        double maximum = findMaximum(selected).getPrice();

        return findMatchingPrices(selected, maximum);
    }

    private static GoldPrice findMinimum(GoldPrice[] entries) {
        GoldPrice minimum = entries[0];

        for (int i = 1; i < entries.length; i++) {
            if (entries[i].getPrice() < minimum.getPrice()) {
                minimum = entries[i];
            }
        }

        return minimum;
    }

    public GoldPrice getMinimum() {
        return findMinimum(prices);
    }

    public GoldPrice getMinimum(int year) {
        return findMinimum(requirePricesByYear(year));
    }

    public GoldPrice[] getMinimums() {
        return findMatchingPrices(prices, getMinimum().getPrice());
    }

    public GoldPrice[] getMinimums(int year) {
        GoldPrice[] selected = requirePricesByYear(year);
        double minimum = findMinimum(selected).getPrice();

        return findMatchingPrices(selected, minimum);
    }

    public GoldPrice findPrice(String date) {
        if (!InputValidator.isValidDate(date)) {
            throw new IllegalArgumentException("Invalid date: " + date);
        }

        for (GoldPrice price : prices) {
            if (price.getDate().equals(date)) {
                return price;
            }
        }

        return null;
    }

    public GoldPrice getLatestPrice() {
        return prices[prices.length - 1];
    }

    public GoldPrice getEarliestPrice() {
        return prices[0];
    }

    private GoldPrice requirePurchasePrice(String date) {
        if (!InputValidator.isValidPurchaseDate(date)) {
            throw new IllegalArgumentException("Invalid purchase date: " + date);
        }

        GoldPrice price = findPrice(date);

        if (price == null) {
            throw new IllegalArgumentException("No price available for date: " + date);
        }

        return price;
    }

    private static double calculateValue(double ounces, double price) {
        if (!InputValidator.isValidAmount(ounces)) {
            throw new IllegalArgumentException("Invalid amount of gold: " + ounces);
        }

        if (!InputValidator.isValidAmount(price)) {
            throw new IllegalArgumentException("Invalid gold price: " + price);
        }

        double value = ounces * price;

        if (!InputValidator.isValidAmount(value)) {
            throw new ArithmeticException("Value is outside supported numerical limits.");
        }

        return value;
    }

    public double calculatePurchaseValue(String date, double ounces) {
        GoldPrice purchasePrice = requirePurchasePrice(date);

        return calculateValue(ounces, purchasePrice.getPrice());
    }

    public double calculateCurrentValue(double ounces, double currentPrice) {
        return calculateValue(ounces, currentPrice);
    }

    public double calculateProfit(String date, double ounces, double currentPrice) {
        double purchaseValue = calculatePurchaseValue(date, ounces);
        double currentValue = calculateCurrentValue(ounces, currentPrice);

        return currentValue - purchaseValue;
    }

    public double calculateReturn(String date, double currentPrice) {
        if (!InputValidator.isValidAmount(currentPrice)) {
            throw new IllegalArgumentException("Invalid current price: " + currentPrice);
        }

        double purchasePrice = requirePurchasePrice(date).getPrice();

        double percentage = (currentPrice - purchasePrice) / purchasePrice * 100;

        if (!Double.isFinite(percentage)) {
            throw new ArithmeticException("Return is outside supported numerical limits.");
        }

        return percentage;
    }

    public int[] getAvailableYears() {
        LinkedHashSet<Integer> years = new LinkedHashSet<>();

        for (GoldPrice price : prices) {
            years.add(price.getYear());
        }

        return years.stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }
}