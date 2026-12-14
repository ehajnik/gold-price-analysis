package gold;

public class GoldDataset {
    private final GoldPrice[] prices;

    public GoldDataset(GoldPrice[] prices) {
        this.prices = prices;
    }

    public GoldPrice[] getPrices() {
        return prices;
    }

    public int getSize() {
        return prices.length;
    }
}