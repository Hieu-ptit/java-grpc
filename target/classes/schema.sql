DROP TABLE IF EXISTS orders CASCADE;

CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        customer_name VARCHAR(255) NOT NULL,
                        customer_email VARCHAR(255) NOT NULL,
                        items TEXT,
                        total_amount DECIMAL(10, 2) DEFAULT 0,
                        status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                        shipping_address TEXT NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_orders_customer_email ON orders(customer_email);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);

INSERT INTO orders (customer_name, customer_email, items, total_amount, status, shipping_address, created_at, updated_at)
VALUES
    ('Nguyen Van A', 'nguyenvana@example.com', '[{"name":"Product A","price":100.0,"quantity":1}]', 100.00, 'PENDING', '123 Nguyen Hue, Ho Chi Minh City', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Tran Thi B', 'tranthib@example.com', '[{"name":"Product B","price":200.0,"quantity":2}]', 400.00, 'SHIPPED', '456 Le Loi, Hanoi', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Le Van C', 'levanc@example.com', '[{"name":"Product C","price":150.0,"quantity":1}]', 150.00, 'DELIVERED', '789 Tran Hung Dao, Da Nang', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);