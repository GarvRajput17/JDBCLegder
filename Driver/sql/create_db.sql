
CREATE DATABASE restaurant_billing;

USE restaurant_billing;

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    order_date DATE NOT NULL,
    order_status BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE menu (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(50) NOT NULL,
    price DECIMAL NOT NULL
    
);

CREATE TABLE order_items (
    product_id INT NOT NULL,
    order_id INT NOT NULL,
    product_name VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    price_per_item DECIMAL NOT NULL,
    PRIMARY KEY (product_id, order_id),
    FOREIGN KEY (product_id) REFERENCES menu(product_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE billing (
    bill_id INT PRIMARY KEY,
    order_id INT NOT NULL,
    total_amount DECIMAL NOT NULL,
    billing_info VARCHAR(50) NOT NULL,
    is_processed BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

