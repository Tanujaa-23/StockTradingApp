package ui;

import model.*;
import service.TradingService;
import storage.InMemoryDatabase;

import java.util.List;
import java.util.Scanner;

/**
 * Presentation layer — console-based UI.
 */
public class ConsoleUI {

    private final TradingService service;
    private final Scanner scanner;
    private User currentUser;

    public ConsoleUI() {
        this.service = new TradingService(new InMemoryDatabase());
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    // ── Menus ─────────────────────────────────────────────────────────────────

    private void showAuthMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║        AUTHENTICATION        ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Login                    ║");
        System.out.println("║  2. Register                 ║");
        System.out.println("║  3. Exit                     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.print("Choice: ");

        switch (readLine()) {
            case "1" -> handleLogin();
            case "2" -> handleRegister();
            case "3" -> { System.out.println("Goodbye!"); System.exit(0); }
            default  -> System.out.println("Invalid option.");
        }
    }

    private void showMainMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.printf ("║  Welcome, %-27s║%n", currentUser.getUsername() + "!");
        System.out.printf ("║  Balance: $%-26s║%n", String.format("%.2f", currentUser.getBalance()));
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. View Available Stocks            ║");
        System.out.println("║  2. Buy Stock                        ║");
        System.out.println("║  3. Sell Stock                       ║");
        System.out.println("║  4. View Portfolio                   ║");
        System.out.println("║  5. Transaction History              ║");
        System.out.println("║  6. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Choice: ");

        switch (readLine()) {
            case "1" -> viewStocks();
            case "2" -> handleBuy();
            case "3" -> handleSell();
            case "4" -> viewPortfolio();
            case "5" -> viewHistory();
            case "6" -> { currentUser = null; System.out.println("Logged out."); }
            default  -> System.out.println("Invalid option.");
        }
    }

    // ── Auth Handlers ─────────────────────────────────────────────────────────

    private void handleLogin() {
        System.out.print("Username: ");
        String username = readLine();
        System.out.print("Password: ");
        String password = readLine();

        User user = service.login(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("Login successful! Welcome back, " + user.getUsername() + ".");
        } else {
            System.out.println("ERROR: Invalid username or password.");
        }
    }

    private void handleRegister() {
        System.out.print("Choose username: ");
        String username = readLine();
        System.out.print("Choose password: ");
        String password = readLine();
        System.out.print("Initial deposit ($): ");
        double balance;
        try { balance = Double.parseDouble(readLine()); }
        catch (NumberFormatException e) { System.out.println("ERROR: Invalid amount."); return; }

        User user = service.register(username, password, balance);
        if (user != null) {
            currentUser = user;
            System.out.println("Registration successful! Account created with $" + String.format("%.2f", balance));
        } else {
            System.out.println("ERROR: Username already taken.");
        }
    }

    // ── Trading Handlers ──────────────────────────────────────────────────────

    private void viewStocks() {
        System.out.println("\n--- Available Stocks ---");
        System.out.printf("%-6s | %-25s | %-12s | %s%n", "Symbol", "Company", "Price", "Available");
        System.out.println("-".repeat(62));
        service.getDb().getStocks().values().stream()
                .sorted((a, b) -> a.getSymbol().compareTo(b.getSymbol()))
                .forEach(System.out::println);
    }

    private void handleBuy() {
        viewStocks();
        System.out.print("\nEnter stock symbol: ");
        String symbol = readLine();
        System.out.print("Enter quantity: ");
        int qty;
        try { qty = Integer.parseInt(readLine()); }
        catch (NumberFormatException e) { System.out.println("ERROR: Invalid quantity."); return; }

        System.out.println(service.buyStock(currentUser, symbol, qty));
    }

    private void handleSell() {
        viewPortfolio();
        System.out.print("\nEnter stock symbol to sell: ");
        String symbol = readLine();
        System.out.print("Enter quantity: ");
        int qty;
        try { qty = Integer.parseInt(readLine()); }
        catch (NumberFormatException e) { System.out.println("ERROR: Invalid quantity."); return; }

        System.out.println(service.sellStock(currentUser, symbol, qty));
    }

    private void viewPortfolio() {
        System.out.println("\n--- Your Portfolio ---");
        service.getPortfolio(currentUser).display(service.getDb().getStocks());
    }

    private void viewHistory() {
        List<Transaction> history = service.getTransactionHistory(currentUser);
        System.out.println("\n--- Transaction History ---");
        if (history.isEmpty()) {
            System.out.println("  No transactions yet.");
        } else {
            history.forEach(t -> System.out.println("  " + t));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String readLine() {
        return scanner.nextLine().trim();
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     STOCK TRADING APPLICATION        ║");
        System.out.println("║         SDLC Demo Project            ║");
        System.out.println("╚══════════════════════════════════════╝");
    }
}
