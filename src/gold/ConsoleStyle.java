package gold;

public final class ConsoleStyle {

    private ConsoleStyle() {
    }

    public static void printMainMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║           GOLD PRICE ANALYZER            ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Monthly prices                       ║");
        System.out.println("║  2. Annual statistics                    ║");
        System.out.println("║  3. Historical maximum and minimum       ║");
        System.out.println("║  4. Annual maximum and minimum           ║");
        System.out.println("║  5. Current gold price                   ║");
        System.out.println("║  6. Investment valuation                 ║");
        System.out.println("║  7. Dataset information                  ║");
        System.out.println("║  8. Settings                             ║");
        System.out.println("║  0. Exit                                 ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print("\nSelect an option: ");
    }
}
