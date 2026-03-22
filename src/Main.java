import ui.ConsoleUI;

/**
 * Entry point for the Stock Trading Application.
 *
 * Architecture: 3-Tier
 *   UI Layer         -> ui.ConsoleUI
 *   Business Layer   -> service.TradingService
 *   Data Layer       -> storage.InMemoryDatabase
 */
public class Main {
    public static void main(String[] args) {
        new ConsoleUI().start();
    }
}
