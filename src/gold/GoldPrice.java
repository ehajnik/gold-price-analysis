package gold;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class GoldPrice {
    private final String date;
    private final double price;

    @JsonCreator
    public GoldPrice(
            @JsonProperty(value = "Date", required = true) String date,
            @JsonProperty(value = "Price", required = true) double price
    ) {
        if (!InputValidator.isValidDate(date)) {
            throw new IllegalArgumentException("Invalid date: " + date);
        }

        if (!InputValidator.isValidAmount(price)) {
            throw new IllegalArgumentException("Invalid gold price: " + price);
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