import model.*;
import service.TradingService;
import storage.InMemoryDatabase;

/**
 * Unit tests for TradingService.
 * Run manually — no JUnit dependency required.
 *
 * Each test prints PASS or FAIL with details.
 */
public class TradingServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testLoginSuccess();
        testLoginFailure();
        testRegisterNewUser();
        testRegisterDuplicateUser();
        testBuyStockSuccess();
        testBuyStockInsufficientFunds();
        testBuyStockInvalidSymbol();
        testBuyStockNotEnoughShares();
        testSellStockSuccess();
        testSellStockNotEnoughOwned();
        testPortfolioUpdatesAfterBuy();
        testTransactionHistoryRecorded();

        System.out.println("\n=============================");
        System.out.println("Results: " + passed + " passed, " + failed + " failed.");
        System.out.println("=============================");
    }

    // ── Test Cases ────────────────────────────────────────────────────────────

    static void testLoginSuccess() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        assert_(user != null && user.getUsername().equals("demo"), "testLoginSuccess");
    }

    static void testLoginFailure() {
        TradingService svc = newService();
        User user = svc.login("demo", "wrongpass");
        assert_(user == null, "testLoginFailure");
    }

    static void testRegisterNewUser() {
        TradingService svc = newService();
        User user = svc.register("alice", "pass123", 5000.0);
        assert_(user != null && user.getUsername().equals("alice"), "testRegisterNewUser");
    }

    static void testRegisterDuplicateUser() {
        TradingService svc = newService();
        svc.register("alice", "pass123", 5000.0);
        User dup = svc.register("alice", "other", 1000.0);
        assert_(dup == null, "testRegisterDuplicateUser");
    }

    static void testBuyStockSuccess() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        double balanceBefore = user.getBalance();
        String result = svc.buyStock(user, "AAPL", 5);
        assert_(result.startsWith("SUCCESS") && user.getBalance() < balanceBefore, "testBuyStockSuccess");
    }

    static void testBuyStockInsufficientFunds() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        // AAPL @ 178.50 * 1000 = $178,500 — way more than $10,000
        String result = svc.buyStock(user, "AAPL", 1000);
        assert_(result.startsWith("ERROR") && result.contains("Insufficient"), "testBuyStockInsufficientFunds");
    }

    static void testBuyStockInvalidSymbol() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        String result = svc.buyStock(user, "FAKE", 1);
        assert_(result.startsWith("ERROR") && result.contains("not found"), "testBuyStockInvalidSymbol");
    }

    static void testBuyStockNotEnoughShares() {
        TradingService svc = newService();
        User user = svc.register("rich", "pass", 999999.0);
        // NFLX has 300 available
        String result = svc.buyStock(user, "NFLX", 500);
        assert_(result.startsWith("ERROR") && result.contains("available"), "testBuyStockNotEnoughShares");
    }

    static void testSellStockSuccess() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        svc.buyStock(user, "MSFT", 2);
        double balanceAfterBuy = user.getBalance();
        String result = svc.sellStock(user, "MSFT", 1);
        assert_(result.startsWith("SUCCESS") && user.getBalance() > balanceAfterBuy, "testSellStockSuccess");
    }

    static void testSellStockNotEnoughOwned() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        String result = svc.sellStock(user, "AAPL", 10); // owns 0
        assert_(result.startsWith("ERROR") && result.contains("portfolio"), "testSellStockNotEnoughOwned");
    }

    static void testPortfolioUpdatesAfterBuy() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        svc.buyStock(user, "TSLA", 3);
        Portfolio p = svc.getPortfolio(user);
        assert_(p.getQuantity("TSLA") == 3, "testPortfolioUpdatesAfterBuy");
    }

    static void testTransactionHistoryRecorded() {
        TradingService svc = newService();
        User user = svc.login("demo", "demo123");
        svc.buyStock(user, "GOOGL", 2);
        svc.sellStock(user, "GOOGL", 1);
        int size = svc.getTransactionHistory(user).size();
        assert_(size == 2, "testTransactionHistoryRecorded");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    static TradingService newService() {
        return new TradingService(new InMemoryDatabase());
    }

    static void assert_(boolean condition, String testName) {
        if (condition) {
            System.out.println("  PASS: " + testName);
            passed++;
        } else {
            System.out.println("  FAIL: " + testName);
            failed++;
        }
    }
}
