-- Initial product data
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'Laptop Pro 15', 'High-performance laptop with 16GB RAM', 1299.99, 'Electronics', 50, true);
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'Wireless Mouse', 'Ergonomic wireless mouse', 29.99, 'Electronics', 200, true);
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'USB-C Cable', '2m USB-C to USB-A cable', 12.99, 'Accessories', 500, true);
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'Mechanical Keyboard', 'RGB mechanical keyboard', 89.99, 'Electronics', 75, true);
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'Monitor 27"', '4K UHD monitor', 399.99, 'Electronics', 30, true);
INSERT INTO Product (id, name, description, price, category, stock, active) VALUES (nextval('Product_SEQ'), 'Webcam HD', '1080p webcam with microphone', 59.99, 'Electronics', 100, false);
