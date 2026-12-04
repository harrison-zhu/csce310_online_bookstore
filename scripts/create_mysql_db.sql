-- resets databases if need to be recreated
DROP DATABASE IF EXISTS users_db;
DROP DATABASE IF EXISTS orders_db;

CREATE DATABASE users_db;
USE users_db;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash CHAR(60) NOT NULL,
    user_role VARCHAR(20) NOT NULL
);

CREATE TABLE sessions (
    token CHAR(64) PRIMARY KEY,
    user_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE DATABASE orders_db;
USE orders_db;

CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    payment_status ENUM('Pending','Paid') NOT NULL DEFAULT 'Pending',
    bill_path VARCHAR(255) NULL, 
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_orders_user (user_id)
);

CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    book_id VARCHAR(24) NOT NULL, 
    title VARCHAR(255) NOT NULL, 
    author VARCHAR(255) NOT NULL, 
    unit_price DECIMAL(10,2) NOT NULL, 
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0)
);