package gold;

import java.io.IOException;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            GoldDataset dataset = CsvLoader.loadLatest();

            ConsoleMenu menu = new ConsoleMenu(dataset);
            menu.start();

        } catch (IOException | IllegalArgumentException e) {
            ConsoleStyle.printError("Application initialization failed: " + e.getMessage());
        }
    }
}
