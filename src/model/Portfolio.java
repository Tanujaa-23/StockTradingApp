package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds a user's stock holdings: symbol -> quantity owned.
 */
public class Portfolio {
    private int userId;
    // symbol -> quantity
    private Map<String, Integer> holdings;

    public Portfolio(int userId) {
        this.userId = userId;
        this.holdings = new HashMap<>();
    }

    public int getUserId() { return userId; }

    public Map<String, Integer> getHoldings() { return holdings; }

    public void addShares(String symbol, int quantity) {
        holdings.merge(symbol, quantity, Integer::sum);
    }

    /** Returns false if not enough shares to sell. */
    public boolean removeShares(String symbol, int quantity) {
        int current = holdings.getOrDefault(symbol, 0);
        if (current < quantity) return false;
        if (current == quantity) holdings.remove(symbol);
        else holdings.put(symbol, current - quantity);
        return true;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public void display(Map<String, Stock> stockMap) {
        if (holdings.isEmpty()) {
            System.out.println("  Portfolio is empty.");
            return;
        }
        System.out.printf("  %-6s | %-8s | %-10s | %-12s%n", "Symbol", "Qty", "Price", "Market Value");
        System.out.println("  " + "-".repeat(46));
        double total = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = stockMap.get(entry.getKey());
            double value = s != null ? s.getPrice() * entry.getValue() : 0;
            total += value;
            System.out.printf("  %-6s | %-8d | $%-9.2f | $%-11.2f%n",
                    entry.getKey(), entry.getValue(),
                    s != null ? s.getPrice() : 0, value);
        }
        System.out.println("  " + "-".repeat(46));
        System.out.printf("  Total Portfolio Value: $%.2f%n", total);
    }
}
