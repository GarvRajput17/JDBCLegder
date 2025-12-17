
INSERT INTO menu (product_id, product_name, price) VALUES
(1, 'Pizza', 400),
(2, 'Burger', 258),
(3, 'Pasta', 299),
(4, 'Salad', 99),
(5, 'Beer', 350),
(6, 'Ginger Ale', 150),
(7, 'Water', 50),
(8, 'Coffee', 200),
(9, 'Tea', 150),
(10, 'Juice', 120);


INSERT INTO orders (order_id, order_date, order_status) VALUES
(1, '2025-04-30', true),
(2, '2025-04-30', true),
(3, '2025-05-01', false);


INSERT INTO order_items (product_id, order_id, product_name, quantity, price_per_item) VALUES 
(1, 1, 'Pizza', 2, 400),
(2, 1, 'Burger', 1, 258),
(3, 1, 'Pasta', 3, 299),
(4, 2, 'Salad', 5, 99),
(5, 2, 'Beer', 2, 350),
(6, 3, 'Ginger Ale', 1, 150),
(7, 3, 'Water', 4, 50);


INSERT INTO billing (bill_id, order_id, total_amount, billing_info, is_processed) VALUES 
(1, 1, 1857, 'UPI', true),
(2, 2, 1099, 'Credit_Card', true),
(3, 3, 350, 'Cash', false);
