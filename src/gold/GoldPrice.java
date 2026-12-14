package gold;

public final class GoldPrice {
    private final String date;
    private final double price;

    public GoldPrice(String date, double price) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Invalid gold price.");
        }

        this.date = date;
        this.price = price;
    }

    public String getDate() {
        return date;
    }

    public double getPrice() {
        return price;
    }

    public int getYear() {
        return Integer.parseInt(date.substring(0, 4));
    }

    public int getMonth() {
        return Integer.parseInt(date.substring(5, 7));
    }
}