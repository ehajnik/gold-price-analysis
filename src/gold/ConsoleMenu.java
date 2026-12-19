package gold;

public class ConsoleMenu {
    private final GoldDataset dataset;

    public ConsoleMenu(GoldDataset dataset) {
        this.dataset = dataset;
    }

    public void start() {
        ConsoleStyle.printMainMenu();
    }
}
