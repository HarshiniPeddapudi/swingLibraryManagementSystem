-- Library Management System DB
-- Tested on MySQL 8.x

CREATE DATABASE IF NOT EXISTS library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library_db;

-- USERS: login + role
DROP TABLE IF EXISTS users;
CREATE TABLE users (
  user_id   INT AUTO_INCREMENT PRIMARY KEY,
  username  VARCHAR(50) NOT NULL UNIQUE,
  password  VARCHAR(100) NOT NULL,         -- demo purpose (store hashed in real apps)
  role      ENUM('admin','user') NOT NULL
) ENGINE=InnoDB;

-- BOOKS: catalog + availability
DROP TABLE IF EXISTS books;
CREATE TABLE books (
  book_id     INT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(150) NOT NULL,
  author      VARCHAR(100) NOT NULL,
  category    VARCHAR(60),
  total_qty   INT NOT NULL DEFAULT 1,      -- total copies the library owns
  avail_qty   INT NOT NULL DEFAULT 1,      -- copies currently available
  UNIQUE KEY uq_book_nodup (title, author) -- prevent exact duplicates
) ENGINE=InnoDB;

-- TRANSACTIONS: borrow/return + fines
DROP TABLE IF EXISTS transactions;
CREATE TABLE transactions (
  transaction_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT NOT NULL,
  book_id        INT NOT NULL,
  borrow_date    DATE NOT NULL,
  due_date       DATE NOT NULL,
  return_date    DATE DEFAULT NULL,
  fine           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  CONSTRAINT fk_tx_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_tx_book FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
  KEY idx_tx_user (user_id),
  KEY idx_tx_book (book_id),
  KEY idx_tx_dates (borrow_date, due_date, return_date)
) ENGINE=InnoDB;

-- Seed data
INSERT INTO users (username, password, role) VALUES
  ('admin', 'admin123', 'admin'),
  ('john',  'user123',  'user');

INSERT INTO books (title, author, category, total_qty, avail_qty) VALUES
  ('Java: The Complete Reference', 'Herbert Schildt', 'Programming', 5, 5),
  ('Database System Concepts', 'Silberschatz', 'Database', 3, 3),
  ('Clean Code', 'Robert C. Martin', 'Programming', 4, 4);
