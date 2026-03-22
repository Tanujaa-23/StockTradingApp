package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    public enum Type { BUY, SELL }

    private static int counter = 1;

    private int transactionId;
    private int userId;
    private String symbol;
    private Type type;
    private int quantity;
    private double pricePerShare;
    private LocalDateTime timestamp;

    public Transaction(int userId, String symbol, Type type, int quantity, double pricePerShare) {
        this.transactionId = counter++;
        this.userId = userId;
        this.symbol = symbol;
        this.type = type;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.timestamp = LocalDateTime.now();
    }

    public int getTransactionId() { return transactionId; }
    public int getUserId() { return userId; }
    public String getSymbol() { return symbol; }
    public Type getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getPricePerShare() { return pricePerShare; }
    public double getTotalAmount() { return quantity * pricePerShare; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%d] %-4s | %-6s | Qty: %-4d | @$%-8.2f | Total: $%-10.2f | %s",
                transactionId, type, symbol, quantity, pricePerShare,
                getTotalAmount(), timestamp.format(fmt));
    }
}
