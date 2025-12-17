-- Modify columns in the menu table
ALTER TABLE menu
MODIFY product_name VARCHAR(50) NOT NULL;

ALTER TABLE menu
MODIFY price DECIMAL(10,2) NOT NULL;

-- Add foreign key constraints to order_items
ALTER TABLE order_items
ADD CONSTRAINT fk_product_id 
FOREIGN KEY (product_id) REFERENCES menu(product_id)
ON DELETE CASCADE
ON UPDATE CASCADE;

ALTER TABLE order_items
ADD CONSTRAINT fk_order_id
FOREIGN KEY (order_id) REFERENCES orders(order_id)
ON DELETE CASCADE
ON UPDATE CASCADE;

-- Add CHECK constraint for quantity in order_items
ALTER TABLE order_items
MODIFY quantity INT NOT NULL;



-- Add CHECK constraint for total_amount in billing
ALTER TABLE billing
MODIFY total_amount DECIMAL(10,2) NOT NULL;

ALTER TABLE billing
ADD CONSTRAINT check_amount 
CHECK (total_amount > 0);