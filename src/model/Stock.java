package model;

public class Stock {
    private String symbol;
    private String companyName;
    private double price;
    private int availableShares;

    public Stock(String symbol, String companyName, double price, int availableShares) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
        this.availableShares = availableShares;
    }

    public String getSymbol() { return symbol; }
    public String getCompanyName() { return companyName; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getAvailableShares() { return availableShares; }
    public void setAvailableShares(int availableShares) { this.availableShares = availableShares; }

    @Override
    public String toString() {
        return String.format("%-6s | %-25s | $%-10.2f | Shares: %d",
                symbol, companyName, price, availableShares);
    }
}
