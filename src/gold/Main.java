package gold;

import java.io.IOException;
import java.util.Locale;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            GoldDataset dataset = CsvLoader.loadLatest();

            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║          GOLD PRICE ANALYZER           ║");
            System.out.println("╚════════════════════════════════════════╝");

            System.out.println();
            System.out.println("Dataset loaded successfully.");
            System.out.println();

            System.out.printf(Locale.US, "%-24s %,d%n",
                    "Observations:", dataset.getSize());

            System.out.printf("%-24s %s%n",
                    "Earliest observation:",
                    dataset.getEarliestPrice().getDate());

            System.out.printf("%-24s %s%n",
                    "Latest observation:",
                    dataset.getLatestPrice().getDate());

            System.out.printf(Locale.US, "%-24s $%,.2f/oz%n",
                    "Latest historical price:",
                    dataset.getLatestPrice().getPrice());

            ConsoleMenu menu = new ConsoleMenu(dataset);
            menu.start();

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Application initialization failed: " + e.getMessage());
        }
    }
}
