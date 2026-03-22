# Stock Trading Application — SDLC Documentation

---

## 1. REQUIREMENT ANALYSIS

### Functional Requirements

| ID  | Requirement           | Description                                                  |
|-----|-----------------------|--------------------------------------------------------------|
| FR1 | User Registration     | New users can create an account with username, password, and initial deposit |
| FR2 | User Login            | Registered users authenticate with username and password     |
| FR3 | View Available Stocks | Users can see all stocks with symbol, price, and availability |
| FR4 | Buy Stock             | Users can purchase shares if they have sufficient balance     |
| FR5 | Sell Stock            | Users can sell shares they own                               |
| FR6 | View Portfolio        | Users can see their current holdings and market value        |
| FR7 | Transaction History   | Users can view all past buy/sell transactions                |

### Non-Functional Requirements

| Category    | Requirement                                                                 |
|-------------|-----------------------------------------------------------------------------|
| Security    | Passwords must be hashed (bcrypt in production). Input validation on all fields. |
| Performance | Trade execution < 200ms. Portfolio load < 500ms for up to 1000 holdings.   |
| Scalability | Architecture supports migration from in-memory to RDBMS without logic changes. |
| Reliability | Transactions are atomic — balance and stock quantity update together or not at all. |
| Usability   | Clear error messages for every failure scenario.                            |

---

## 2. SYSTEM DESIGN

### 3-Tier Architecture

```
┌─────────────────────────────────────────────────────┐
│                  PRESENTATION TIER                   │
│              ui.ConsoleUI (console I/O)              │
└──────────────────────┬──────────────────────────────┘
                       │ calls
┌──────────────────────▼──────────────────────────────┐
│                 BUSINESS LOGIC TIER                  │
│           service.TradingService                     │
│  (login, register, buyStock, sellStock, queries)     │
└──────────────────────┬──────────────────────────────┘
                       │ reads/writes
┌──────────────────────▼──────────────────────────────┐
│                    DATA TIER                         │
│           storage.InMemoryDatabase                   │
│     (Users, Stocks, Transactions, Portfolios)        │
│           [replaceable with MySQL/JPA]               │
└─────────────────────────────────────────────────────┘
```

### UML — Use Case Diagram (text)

```
         ┌─────────────────────────────────────────┐
         │          Stock Trading System            │
         │                                          │
         │  ┌──────────┐   ┌──────────────────┐    │
         │  │ Register │   │ View Stocks      │    │
         │  └──────────┘   └──────────────────┘    │
         │  ┌──────────┐   ┌──────────────────┐    │
[User]───┼─▶│  Login   │   │   Buy Stock      │    │
         │  └──────────┘   └──────────────────┘    │
         │  ┌──────────┐   ┌──────────────────┐    │
         │  │  Logout  │   │   Sell Stock     │    │
         │  └──────────┘   └──────────────────┘    │
         │                 ┌──────────────────┐    │
         │                 │ View Portfolio   │    │
         │                 └──────────────────┘    │
         │                 ┌──────────────────┐    │
         │                 │ View Tx History  │    │
         │                 └──────────────────┘    │
         └─────────────────────────────────────────┘
```

### UML — Class Diagram (text)

```
┌──────────────────┐       ┌──────────────────┐
│      User        │       │      Stock       │
├──────────────────┤       ├──────────────────┤
│ -userId: int     │       │ -symbol: String  │
│ -username: String│       │ -companyName     │
│ -password: String│       │ -price: double   │
│ -balance: double │       │ -availableShares │
├──────────────────┤       ├──────────────────┤
│ +getters/setters │       │ +getters/setters │
└────────┬─────────┘       └──────────────────┘
         │ 1                        │
         │                          │
         ▼ 1                        ▼ *
┌──────────────────┐       ┌──────────────────┐
│    Portfolio     │       │  Transaction     │
├──────────────────┤       ├──────────────────┤
│ -userId: int     │       │ -transactionId   │
│ -holdings: Map   │       │ -userId: int     │
├──────────────────┤       │ -symbol: String  │
│ +addShares()     │       │ -type: BUY/SELL  │
│ +removeShares()  │       │ -quantity: int   │
│ +display()       │       │ -pricePerShare   │
└──────────────────┘       │ -timestamp       │
                           └──────────────────┘
                                    ▲
                                    │ manages
                           ┌────────┴─────────┐
                           │  TradingService  │
                           ├──────────────────┤
                           │ -db: InMemoryDB  │
                           ├──────────────────┤
                           │ +login()         │
                           │ +register()      │
                           │ +buyStock()      │
                           │ +sellStock()     │
                           │ +getPortfolio()  │
                           │ +getHistory()    │
                           └──────────────────┘
```

### UML — Sequence Diagram: Buy Stock

```
User        ConsoleUI       TradingService      InMemoryDatabase
 │               │                │                    │
 │─ "2. Buy" ───▶│                │                    │
 │               │─ buyStock() ──▶│                    │
 │               │                │─ getStocks() ─────▶│
 │               │                │◀── Stock ──────────│
 │               │                │─ validate balance  │
 │               │                │─ deduct balance    │
 │               │                │─ update shares ───▶│
 │               │                │─ addShares() ─────▶│
 │               │                │─ add Transaction ─▶│
 │               │◀─ "SUCCESS" ───│                    │
 │◀─ print msg ──│                │                    │
```

---

## 3. IMPLEMENTATION

See `src/` directory:

```
src/
├── Main.java                    ← entry point
├── model/
│   ├── User.java
│   ├── Stock.java
│   ├── Portfolio.java
│   └── Transaction.java
├── service/
│   └── TradingService.java      ← all business logic
├── storage/
│   └── InMemoryDatabase.java    ← data layer
└── ui/
    └── ConsoleUI.java           ← presentation layer
```

---

## 4. DATABASE

MySQL schema is in `sql/schema.sql`. Tables:

- `users` — stores credentials and balance
- `stocks` — stock catalog with live price and available shares
- `transactions` — every buy/sell event
- `portfolio` — a VIEW derived from transactions (no redundant storage)

To switch from in-memory to MySQL, replace `InMemoryDatabase` with a JDBC-backed implementation of the same interface.

---

## 5. TESTING

Test file: `test/TradingServiceTest.java` (no JUnit needed — runs standalone).

### Test Cases & Expected Output

| Test                            | Input                          | Expected Output                        |
|---------------------------------|--------------------------------|----------------------------------------|
| testLoginSuccess                | user=demo, pass=demo123        | PASS — returns User object             |
| testLoginFailure                | user=demo, pass=wrongpass      | PASS — returns null                    |
| testRegisterNewUser             | user=alice, pass=pass123       | PASS — returns new User                |
| testRegisterDuplicateUser       | register alice twice           | PASS — second call returns null        |
| testBuyStockSuccess             | buy 5 AAPL                     | PASS — balance decreases by $892.50    |
| testBuyStockInsufficientFunds   | buy 1000 AAPL ($178,500)       | PASS — ERROR: Insufficient funds       |
| testBuyStockInvalidSymbol       | buy 1 FAKE                     | PASS — ERROR: not found                |
| testBuyStockNotEnoughShares     | buy 500 NFLX (only 300 avail)  | PASS — ERROR: available                |
| testSellStockSuccess            | buy 2 MSFT, sell 1             | PASS — balance increases               |
| testSellStockNotEnoughOwned     | sell 10 AAPL (owns 0)          | PASS — ERROR: portfolio                |
| testPortfolioUpdatesAfterBuy    | buy 3 TSLA                     | PASS — portfolio shows qty=3           |
| testTransactionHistoryRecorded  | buy 2 GOOGL, sell 1            | PASS — history has 2 records           |

### Sample Console Session

```
╔══════════════════════════════════════╗
║     STOCK TRADING APPLICATION        ║
╚══════════════════════════════════════╝

║  1. Login
║  2. Register
║  3. Exit
Choice: 1
Username: demo
Password: demo123
Login successful! Welcome back, demo.

║  Balance: $10000.00
║  1. View Available Stocks
║  2. Buy Stock
Choice: 2
Symbol: AAPL   Qty: 5
SUCCESS: Bought 5 shares of AAPL @ $178.50 each. Total: $892.50. Remaining balance: $9107.50
```

---

## 6. DEPLOYMENT (Eclipse IDE)

### Steps to Run

1. Open Eclipse → `File > New > Java Project` → name it `StockTradingApp`
2. Copy the `src/` folder contents into the project's `src/` folder
3. Right-click `Main.java` → `Run As > Java Application`
4. The console opens — use the menu to interact

### Steps to Run Tests

1. Add `test/TradingServiceTest.java` to the project (add `test/` as a source folder)
2. Right-click `TradingServiceTest.java` → `Run As > Java Application`
3. Results print to console

### Command-Line Compilation (alternative)

```bash
# From StockTradingApp/
javac -d out src/model/*.java src/storage/*.java src/service/*.java src/ui/*.java src/Main.java
java -cp out Main

# Tests
javac -d out src/model/*.java src/storage/*.java src/service/*.java test/TradingServiceTest.java
java -cp out TradingServiceTest
```

---

## 7. MAINTENANCE & FUTURE IMPROVEMENTS

| Area              | Improvement                                                                 |
|-------------------|-----------------------------------------------------------------------------|
| Real-time Data    | Integrate Alpha Vantage or Yahoo Finance REST API for live stock prices     |
| GUI               | Replace ConsoleUI with JavaFX or Swing for a graphical interface            |
| Security          | Hash passwords with BCrypt; add JWT-based session tokens                    |
| Persistence       | Replace InMemoryDatabase with MySQL + JDBC or Spring Data JPA               |
| Concurrency       | Add synchronized blocks or optimistic locking for concurrent trades         |
| Notifications     | Email/SMS alerts when stock hits a target price (JavaMail + Twilio)         |
| Analytics         | Profit/loss reports, charts using JFreeChart                                |
| Testing           | Migrate to JUnit 5 + Mockito for proper unit and integration tests          |
| Deployment        | Containerize with Docker; deploy as a Spring Boot REST API                  |
