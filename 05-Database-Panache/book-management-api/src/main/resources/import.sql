-- Initial data for Book table
INSERT INTO Book (id, title, author, isbn, publishedYear, genre, price, available) VALUES (nextval('Book_SEQ'), 'Clean Code', 'Robert C. Martin', '978-0132350884', 2008, 'Programming', 45.99, true);
INSERT INTO Book (id, title, author, isbn, publishedYear, genre, price, available) VALUES (nextval('Book_SEQ'), 'The Pragmatic Programmer', 'Andrew Hunt', '978-0201616224', 1999, 'Programming', 42.50, true);
INSERT INTO Book (id, title, author, isbn, publishedYear, genre, price, available) VALUES (nextval('Book_SEQ'), 'Design Patterns', 'Gang of Four', '978-0201633610', 1994, 'Programming', 54.99, true);
INSERT INTO Book (id, title, author, isbn, publishedYear, genre, price, available) VALUES (nextval('Book_SEQ'), 'Refactoring', 'Martin Fowler', '978-0201485677', 1999, 'Programming', 48.00, false);
INSERT INTO Book (id, title, author, isbn, publishedYear, genre, price, available) VALUES (nextval('Book_SEQ'), 'Domain-Driven Design', 'Eric Evans', '978-0321125217', 2003, 'Architecture', 59.99, true);
