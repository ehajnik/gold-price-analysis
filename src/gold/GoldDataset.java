package gold;

import java.util.Arrays;

public final class GoldDataset {
    private final GoldPrice[] prices;

    public GoldDataset(GoldPrice[] prices) {
        this.prices = Arrays.copyOf(prices, prices.length);
    }

    public GoldPrice[] getPrices() {
        return Arrays.copyOf(prices, prices.length);
    }

    public int getSize() {
        return prices.length;
    }
}