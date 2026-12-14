package gold;

import java.util.Arrays;

public final class GoldDataset {
    private final GoldPrice[] prices;

    public GoldDataset(GoldPrice[] prices) {
        if (prices == null || prices.length == 0) {
            throw new IllegalArgumentException("Dataset cannot be empty.");
        }

        this.prices = Arrays.copyOf(prices, prices.length);

        for (GoldPrice price : this.prices) {
            if (price == null) {
                throw new IllegalArgumentException("Dataset contains a null entry.");
            }
        }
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
}