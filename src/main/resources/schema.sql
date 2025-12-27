DROP TABLE IF EXISTS orders;

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    items TEXT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    shipping_address TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Insert sample data
INSERT INTO orders (customer_name, customer_email, items, total_amount, status, shipping_address, created_at, updated_at)
VALUES 
('Nguyen Van A', 'nguyenvana@example.com', '[{"productName":"Laptop Dell XPS","quantity":1,"price":1500.0},{"productName":"Mouse Logitech","quantity":2,"price":25.0}]', 1550.0, 'PENDING', '123 Nguyen Hue, Ho Chi Minh City', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Tran Thi B', 'tranthib@example.com', '[{"productName":"iPhone 15","quantity":1,"price":999.0}]', 999.0, 'SHIPPED', '456 Le Loi, Hanoi', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Le Van C', 'levanc@example.com', '[{"productName":"Samsung TV 55","quantity":1,"price":800.0},{"productName":"HDMI Cable","quantity":3,"price":10.0}]', 830.0, 'DELIVERED', '789 Tran Hung Dao, Da Nang', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
