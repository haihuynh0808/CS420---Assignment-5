DROP DATABASE IF EXISTS stock_portfolio_db;
CREATE DATABASE stock_portfolio_db;
USE stock_portfolio_db;

CREATE TABLE INVESTOR (
	InvestorID INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    LastName VARCHAR(50) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    Phone VARCHAR(20)
);

CREATE TABLE BROKERAGE_ACCOUNT (
	AccountID INT AUTO_INCREMENT PRIMARY KEY,
    AccountType VARCHAR(50) NOT NULL,
    BrokerName VARCHAR(100) NOT NULL,
    Balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    InvestorID INT NOT NULL
);

CREATE TABLE COMPANY (
	CompanyID INT AUTO_INCREMENT PRIMARY KEY,
    CompanyName VARCHAR(100) NOT NULL,
    Industry VARCHAR(100) NOT NULL,
    Country VARCHAR(100) NOT NULL,
    FoundedYear INT
);

CREATE TABLE STOCK (
	StockID INT AUTO_INCREMENT PRIMARY KEY,
    TickerSymbol VARCHAR(20) NOT NULL,
    ExchangeName VARCHAR(50) NOT NULL,
    CurrentPrice DECIMAL(12,2) NOT NULL,
    CompanyID INT NOT NULL
);

CREATE TABLE TRADE_TRANSACTION (
	TransactionID INT AUTO_INCREMENT PRIMARY KEY,
    TradeDate DATE NOT NULL,
    TradeType VARCHAR(10) NOT NULL,
    Quantity INT NOT NULL,
    PricePerShare DECIMAL(12,2) NOT NULL,
    AccountID INT NOT NULL,
    StockID INT NOT NULL
);

ALTER TABLE BROKERAGE_ACCOUNT
ADD CONSTRAINT fk_account_investor
FOREIGN KEY (InvestorID) REFERENCES INVESTOR(InvestorID)
ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE STOCK
ADD CONSTRAINT fk_stock_company
FOREIGN KEY (CompanyID) REFERENCES COMPANY(CompanyID)
ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE TRADE_TRANSACTION
ADD CONSTRAINT fk_transaction_account
FOREIGN KEY (AccountID) REFERENCES BROKERAGE_ACCOUNT(AccountID)
ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE TRADE_TRANSACTION
ADD CONSTRAINT fk_transaction_stock
FOREIGN KEY (StockID) REFERENCES STOCK(StockID)
ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE TRADE_TRANSACTION
ADD CONSTRAINT chk_trade_type CHECK (TradeType IN ('BUY', 'SELL'));

INSERT INTO INVESTOR (FirstName, LastName, Email, Phone) VALUES
('Hai', 'Huynh', 'hai.huynh@example.com', '206-555-0001'),
('Emma', 'Chen', 'emma.chen@example.com', '206-555-0002'),
('Liam', 'Nguyen', 'liam.nguyen@example.com', NULL),
('Sophia', 'Tran', 'sophia.tran@example.com', '425-555-0004');

INSERT INTO BROKERAGE_ACCOUNT (AccountType, BrokerName, Balance, InvestorID) VALUES
('Individual', 'Fidelity', 15000.00, 1),
('Retirement', 'Charles Schwab', 28000.00, 1),
('Individual', 'Robinhood', 9100.00, 2),
('Joint', 'Vanguard', 45000.00, 3),
('Individual', 'E*TRADE', 12250.00, 4);

INSERT INTO COMPANY (CompanyName, Industry, Country, FoundedYear) VALUES
('Apple Inc.', 'Technology', 'United States', 1976),
('Microsoft Corp.', 'Technology', 'United States', 1975),
('Tesla Inc.', 'Automotive', 'United States', 2003),
('Amazon.com Inc.', 'E-Commerce', 'United States', 1994),
('NVIDIA Corp.', 'Semiconductors', 'United States', 1993);

INSERT INTO STOCK (TickerSymbol, ExchangeName, CurrentPrice, CompanyID) VALUES
('AAPL', 'NASDAQ', 212.50, 1),
('MSFT', 'NASDAQ', 428.75, 2),
('TSLA', 'NASDAQ', 181.20, 3),
('AMZN', 'NASDAQ', 186.40, 4),
('NVDA', 'NASDAQ', 119.80, 5);

INSERT INTO TRADE_TRANSACTION (TradeDate, TradeType, Quantity, PricePerShare, AccountID, StockID) VALUES
('2026-06-01', 'BUY', 10, 210.00, 1, 1),
('2026-06-03', 'BUY', 5, 425.00, 1, 2),
('2026-06-05', 'SELL', 2, 430.00, 1, 2),
('2026-06-07', 'BUY', 8, 178.00, 3, 3),
('2026-06-09', 'BUY', 12, 185.00, 4, 4),
('2026-06-10', 'SELL', 3, 214.00, 2, 1),
('2026-06-11', 'BUY', 20, 118.00, 5, 5),
('2026-06-12', 'BUY', 7, 187.25, 3, 4);
