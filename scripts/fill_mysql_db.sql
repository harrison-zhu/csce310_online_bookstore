USE users_db;
 
INSERT INTO users (user_id, username, email, password_hash, user_role) VALUES
	(1, 'alice', 'alice@example.com', '$2a$10$by2ZcIhkXrTkxw8IbvtDbe6KHAgYYmd2tKIWt7Frd5wr8UEKojnqG', 'customer'),
	(2, 'bob', 'bob@example.com', '$2a$10$0qB2D1HjXY20lSxYrh9PPOt5A6MkhOtugcWwjAU7Fhqg8tX83EgLS', 'customer'),
	(3, 'carol', 'carol@example.com', '$2a$10$rs.zxqVWIrLHg1jhAFj/OOxzsJOFfsgUsCJFAdB3mDatbStWD8FYK', 'customer'),
	(4, 'admin', 'admin@example.com', '$2a$10$/611mbJrABshMTvI20S/a.4XAh8oLplGs7c0dyRwIGLGRBQnB5iyq', 'manager');
 
USE orders_db;
 
INSERT INTO orders (order_id, user_id, total, payment_status, bill_path, created_at) VALUES
	(1, 1, 18.48, 'Paid', NULL, '2026-11-20 10:15:00'),
	(2, 2, 21.98, 'Pending', NULL, '2026-11-25 14:30:00'),
	(3, 3, 74.98, 'Paid', NULL, '2026-11-28 09:05:00'),
	(4, 1, 20.77, 'Pending', NULL, '2026-12-02 16:45:00');
 
INSERT INTO order_items (order_item_id, order_id, book_id, title, author, unit_price, quantity) VALUES
	(1, 1, 1, 'Dune', 'Frank Herbert', 9.99, 1),
	(2, 1, 3, '1984', 'George Orwell', 8.49, 1),
	(3, 2, 5, 'The Hobbit', 'J.R.R. Tolkien', 10.99, 2),
	(4, 3, 25, 'Clean Code', 'Robert C. Martin', 34.99, 1),
	(5, 3, 26, 'The Pragmatic Programmer', 'David Thomas', 39.99, 1),
	(6, 4, 10, 'Frankenstein', 'Mary Shelley', 6.49, 1),
	(7, 4, 11, 'Dracula', 'Bram Stoker', 7.29, 1),
	(8, 4, 4, 'Animal Farm', 'George Orwell', 6.99, 1);
 