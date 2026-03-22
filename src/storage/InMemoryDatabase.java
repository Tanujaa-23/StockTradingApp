package storage;

import model.*;

import java.util.*;

/**
 * Simulates a database using in-memory collections.
 *
 * Tables represented:
 *   users        -> Map<userId, User>
 *   stocks       -> Map<symbol, Stock>
 *   transactions -> List<Transaction>
 *   portfolios   -> Map<userId, Portfolio>
 */
public class InMemoryDatabase {

    private final Map<Integer, User>       users        = new HashMap<>();
    private final Map<String,  Stock>      stocks       = new HashMap<>();
    private final List<Transaction>        transactions = new ArrayList<>();
    private final Map<Integer, Portfolio>  portfolios   = new HashMap<>();

    public InMemoryDatabase() {
        seed();
    }

    /** Pre-populate with sample data. */
    private void seed() {
        // Seed stocks
        addStock(new Stock("AAPL", "Apple Inc.",            178.50, 1000));
        addStock(new Stock("GOOGL","Alphabet Inc.",         140.25, 500));
        addStock(new Stock("MSFT", "Microsoft Corporation", 415.00, 800));
        addStock(new Stock("AMZN", "Amazon.com Inc.",       185.75, 600));
        addStock(new Stock("TSLA", "Tesla Inc.",            175.30, 700));
        addStock(new Stock("NFLX", "Netflix Inc.",          630.00, 300));

        // Seed a demo user
        User demo = new User(1, "demo", "demo123", 10000.00);
        users.put(1, demo);
        portfolios.put(1, new Portfolio(1));
    }

    private void addStock(Stock s) { stocks.put(s.getSymbol(), s); }

    public Map<Integer, User>      getUsers()        { return users; }
    public Map<String,  Stock>     getStocks()       { return stocks; }
    public List<Transaction>       getTransactions() { return transactions; }
    public Map<Integer, Portfolio> getPortfolios()   { return portfolios; }
}
