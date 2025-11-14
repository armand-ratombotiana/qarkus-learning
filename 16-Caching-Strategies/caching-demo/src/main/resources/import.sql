-- Sample products for caching demonstration
INSERT INTO products (id, name, description, price, category, stock_quantity, image_url, active, view_count, created_at, updated_at)
VALUES
(1, 'Laptop Pro 15', 'High-performance laptop with 16GB RAM', 1299.99, 'Electronics', 50, 'https://example.com/laptop.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Wireless Mouse', 'Ergonomic wireless mouse with precision tracking', 29.99, 'Electronics', 200, 'https://example.com/mouse.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'USB-C Hub', '7-in-1 USB-C hub with HDMI and USB ports', 49.99, 'Electronics', 150, 'https://example.com/hub.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Mechanical Keyboard', 'RGB mechanical keyboard with blue switches', 89.99, 'Electronics', 75, 'https://example.com/keyboard.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Monitor 27"', '4K UHD monitor with HDR support', 399.99, 'Electronics', 30, 'https://example.com/monitor.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Office Chair', 'Ergonomic office chair with lumbar support', 249.99, 'Furniture', 40, 'https://example.com/chair.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'Standing Desk', 'Adjustable height standing desk', 499.99, 'Furniture', 25, 'https://example.com/desk.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'Desk Lamp', 'LED desk lamp with adjustable brightness', 39.99, 'Furniture', 100, 'https://example.com/lamp.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'Webcam HD', '1080p webcam with built-in microphone', 79.99, 'Electronics', 60, 'https://example.com/webcam.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'Headphones', 'Noise-cancelling wireless headphones', 199.99, 'Electronics', 80, 'https://example.com/headphones.jpg', true, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Sample users
INSERT INTO users (id, username, email, full_name, profile_image, active, last_login, login_count, created_at, updated_at)
VALUES
(1, 'john_doe', 'john@example.com', 'John Doe', 'https://example.com/john.jpg', true, CURRENT_TIMESTAMP, 10, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'jane_smith', 'jane@example.com', 'Jane Smith', 'https://example.com/jane.jpg', true, CURRENT_TIMESTAMP, 25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'bob_wilson', 'bob@example.com', 'Bob Wilson', 'https://example.com/bob.jpg', true, CURRENT_TIMESTAMP, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Set sequences to continue from last ID
ALTER SEQUENCE products_seq RESTART WITH 11;
ALTER SEQUENCE users_seq RESTART WITH 4;