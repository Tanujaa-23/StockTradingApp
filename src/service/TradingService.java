package service;

import model.*;
import storage.InMemoryDatabase;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic layer — handles all trading operations.
 */
public class TradingService {

    private final InMemoryDatabase db;

    public TradingService(InMemoryDatabase db) {
        this.db = db;
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /** Returns the authenticated User or null on failure. */
    public User login(String username, String password) {
        return db.getUsers().values().stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst().orElse(null);
    }

    /** Returns new User or null if username already taken. */
    public User register(String username, String password, double initialBalance) {
        boolean taken = db.getUsers().values().stream()
                .anyMatch(u -> u.getUsername().equals(username));
        if (taken) return null;
        int id = db.getUsers().size() + 1;
        User user = new User(id, username, password, initialBalance);
        db.getUsers().put(id, user);
        db.getPortfolios().put(id, new Portfolio(id));
        return user;
    }

    // ── Trading ───────────────────────────────────────────────────────────────

    /**
     * Buy shares of a stock for the given user.
     * @return result message
     */
    public String buyStock(User user, String symbol, int quantity) {
        Stock stock = db.getStocks().get(symbol.toUpperCase());
        if (stock == null) return "ERROR: Stock symbol not found.";
        if (quantity <= 0) return "ERROR: Quantity must be positive.";
        if (stock.getAvailableShares() < quantity)
            return "ERROR: Not enough shares available (available: " + stock.getAvailableShares() + ").";

        double cost = stock.getPrice() * quantity;
        if (user.getBalance() < cost)
            return String.format("ERROR: Insufficient funds. Need $%.2f, have $%.2f.", cost, user.getBalance());

        // Commit
        user.setBalance(user.getBalance() - cost);
        stock.setAvailableShares(stock.getAvailableShares() - quantity);
        db.getPortfolios().get(user.getUserId()).addShares(symbol.toUpperCase(), quantity);

        Transaction tx = new Transaction(user.getUserId(), symbol.toUpperCase(),
                Transaction.Type.BUY, quantity, stock.getPrice());
        db.getTransactions().add(tx);

        return String.format("SUCCESS: Bought %d shares of %s @ $%.2f each. Total: $%.2f. Remaining balance: $%.2f",
                quantity, symbol.toUpperCase(), stock.getPrice(), cost, user.getBalance());
    }

    /**
     * Sell shares of a stock for the given user.
     * @return result message
     */
    public String sellStock(User user, String symbol, int quantity) {
        Stock stock = db.getStocks().get(symbol.toUpperCase());
        if (stock == null) return "ERROR: Stock symbol not found.";
        if (quantity <= 0) return "ERROR: Quantity must be positive.";

        Portfolio portfolio = db.getPortfolios().get(user.getUserId());
        if (portfolio.getQuantity(symbol.toUpperCase()) < quantity)
            return "ERROR: Not enough shares in portfolio (owned: " + portfolio.getQuantity(symbol.toUpperCase()) + ").";

        double proceeds = stock.getPrice() * quantity;

        // Commit
        portfolio.removeShares(symbol.toUpperCase(), quantity);
        stock.setAvailableShares(stock.getAvailableShares() + quantity);
        user.setBalance(user.getBalance() + proceeds);

        Transaction tx = new Transaction(user.getUserId(), symbol.toUpperCase(),
                Transaction.Type.SELL, quantity, stock.getPrice());
        db.getTransactions().add(tx);

        return String.format("SUCCESS: Sold %d shares of %s @ $%.2f each. Proceeds: $%.2f. New balance: $%.2f",
                quantity, symbol.toUpperCase(), stock.getPrice(), proceeds, user.getBalance());
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public Portfolio getPortfolio(User user) {
        return db.getPortfolios().get(user.getUserId());
    }

    public List<Transaction> getTransactionHistory(User user) {
        return db.getTransactions().stream()
                .filter(t -> t.getUserId() == user.getUserId())
                .collect(Collectors.toList());
    }

    public InMemoryDatabase getDb() { return db; }
}
