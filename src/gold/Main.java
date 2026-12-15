package gold;

import java.io.IOException;

public class Main {

    private static final String DEFAULT_CSV_PATH = "data/monthly.csv";

    public static void main(String[] args) {

        try {
            GoldDataset dataset = CsvLoader.load(DEFAULT_CSV_PATH);

            System.out.println("Dataset successfully loaded!");
            System.out.println("Number of records: " + dataset.getSize());
            System.out.println("Date range: " + dataset.getEarliestPrice().getDate() + " - " + dataset.getLatestPrice().getDate());

//            ConsoleMenu menu = new ConsoleMenu(dataset);
//            menu.start();

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
