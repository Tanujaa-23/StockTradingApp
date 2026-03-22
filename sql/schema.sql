-- ============================================================
-- Stock Trading Application - MySQL Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS stock_trading;
USE stock_trading;

-- Users table
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)    NOT NULL UNIQUE,
    password      VARCHAR(255)   NOT NULL,   -- store hashed in production
    balance       DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    created_at    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);

-- Stocks table
CREATE TABLE stocks (
    symbol           VARCHAR(10)   PRIMARY KEY,
    company_name     VARCHAR(100)  NOT NULL,
    price            DECIMAL(10,2) NOT NULL,
    available_shares INT           NOT NULL DEFAULT 0
);

-- Transactions table
CREATE TABLE transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT            NOT NULL,
    symbol           VARCHAR(10)    NOT NULL,
    type             ENUM('BUY','SELL') NOT NULL,
    quantity         INT            NOT NULL,
    price_per_share  DECIMAL(10,2)  NOT NULL,
    total_amount     DECIMAL(15,2)  GENERATED ALWAYS AS (quantity * price_per_share) STORED,
    created_at       TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (symbol)  REFERENCES stocks(symbol)
);

-- Portfolio view (derived from transactions)
CREATE VIEW portfolio AS
    SELECT
        user_id,
        symbol,
        SUM(CASE WHEN type = 'BUY'  THEN quantity ELSE 0 END) -
        SUM(CASE WHEN type = 'SELL' THEN quantity ELSE 0 END) AS shares_owned
    FROM transactions
    GROUP BY user_id, symbol
    HAVING shares_owned > 0;

-- Sample data
INSERT INTO stocks VALUES
    ('AAPL',  'Apple Inc.',            178.50, 1000),
    ('GOOGL', 'Alphabet Inc.',         140.25,  500),
    ('MSFT',  'Microsoft Corporation', 415.00,  800),
    ('AMZN',  'Amazon.com Inc.',       185.75,  600),
    ('TSLA',  'Tesla Inc.',            175.30,  700),
    ('NFLX',  'Netflix Inc.',          630.00,  300);

INSERT INTO users (username, password, balance) VALUES
    ('demo', 'demo123', 10000.00);
