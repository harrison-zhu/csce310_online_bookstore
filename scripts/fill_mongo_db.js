db = db.getSiblingDB("bookstore");

db.books.deleteMany({});

db.books.insertMany([
	{
		_id: 1,
		title: "Dune",
		author: "Frank Herbert",
		price: 9.99,
		stock: 12,
		reviews: [
			{ user_id: 1, username: "alice", rating: 5, comment: "A classic. The world-building is incredible.", created_at: ISODate("2026-11-22T12:00:00Z") }
		]
	},
	{ _id: 2, title: "Children of Dune", author: "Frank Herbert", price: 10.49, stock: 6, reviews: [] },
	{
		_id: 3,
		title: "1984",
		author: "George Orwell",
		price: 8.49,
		stock: 20,
		reviews: [
			{ user_id: 1, username: "alice", rating: 4, comment: "Still relevant today.", created_at: ISODate("2026-11-22T12:05:00Z") },
			{ user_id: 3, username: "carol", rating: 5, comment: "Chilling and brilliant.", created_at: ISODate("2026-11-29T18:20:00Z") }
		]
	},
	{ _id: 4, title: "Animal Farm", author: "George Orwell", price: 6.99, stock: 15, reviews: [] },
	{
		_id: 5,
		title: "The Hobbit",
		author: "J.R.R. Tolkien",
		price: 10.99,
		stock: 15,
		reviews: [
			{ user_id: 2, username: "bob", rating: 4, comment: "Fun adventure, great for any age.", created_at: ISODate("2026-11-27T20:10:00Z") }
		]
	},
	{ _id: 6, title: "The Fellowship of the Ring", author: "J.R.R. Tolkien", price: 12.99, stock: 10, reviews: [] },
	{ _id: 7, title: "The Two Towers", author: "J.R.R. Tolkien", price: 12.99, stock: 8, reviews: [] },
	{ _id: 8, title: "Pride and Prejudice", author: "Jane Austen", price: 7.49, stock: 18, reviews: [] },
	{ _id: 9, title: "Emma", author: "Jane Austen", price: 7.99, stock: 9, reviews: [] },
	{ _id: 10, title: "Frankenstein", author: "Mary Shelley", price: 6.49, stock: 14, reviews: [] },
	{ _id: 11, title: "Dracula", author: "Bram Stoker", price: 7.29, stock: 11, reviews: [] },
	{ _id: 12, title: "The Great Gatsby", author: "F. Scott Fitzgerald", price: 9.49, stock: 16, reviews: [] },
	{ _id: 13, title: "To Kill a Mockingbird", author: "Harper Lee", price: 11.99, stock: 13, reviews: [] },
	{ _id: 14, title: "Brave New World", author: "Aldous Huxley", price: 10.29, stock: 7, reviews: [] },
	{ _id: 15, title: "Fahrenheit 451", author: "Ray Bradbury", price: 9.79, stock: 10, reviews: [] },
	{ _id: 16, title: "The Catcher in the Rye", author: "J.D. Salinger", price: 8.99, stock: 12, reviews: [] },
	{ _id: 17, title: "Moby-Dick", author: "Herman Melville", price: 11.49, stock: 5, reviews: [] },
	{ _id: 18, title: "Crime and Punishment", author: "Fyodor Dostoevsky", price: 12.49, stock: 6, reviews: [] },
	{ _id: 19, title: "The Brothers Karamazov", author: "Fyodor Dostoevsky", price: 14.99, stock: 4, reviews: [] },
	{ _id: 20, title: "Foundation", author: "Isaac Asimov", price: 9.29, stock: 9, reviews: [] },
	{ _id: 21, title: "I, Robot", author: "Isaac Asimov", price: 8.79, stock: 11, reviews: [] },
	{ _id: 22, title: "Neuromancer", author: "William Gibson", price: 10.99, stock: 7, reviews: [] },
	{ _id: 23, title: "The Left Hand of Darkness", author: "Ursula K. Le Guin", price: 10.49, stock: 8, reviews: [] },
	{ _id: 24, title: "A Wizard of Earthsea", author: "Ursula K. Le Guin", price: 8.99, stock: 10, reviews: [] },
	{
		_id: 25,
		title: "Clean Code",
		author: "Robert C. Martin",
		price: 34.99,
		stock: 6,
		reviews: [
			{ user_id: 3, username: "carol", rating: 3, comment: "Useful advice, but a bit preachy.", created_at: ISODate("2026-11-30T08:45:00Z") }
		]
	},
	{ _id: 26, title: "The Pragmatic Programmer", author: "David Thomas", price: 39.99, stock: 5, reviews: [] },
	{ _id: 27, title: "Design Patterns", author: "Erich Gamma", price: 44.99, stock: 4, reviews: [] },
	{ _id: 28, title: "Introduction to Algorithms", author: "Thomas H. Cormen", price: 89.99, stock: 3, reviews: [] },
	{ _id: 29, title: "Database System Concepts", author: "Abraham Silberschatz", price: 79.99, stock: 4, reviews: [] },
	{ _id: 30, title: "Computer Networking: A Top-Down Approach", author: "James Kurose", price: 74.99, stock: 3, reviews: [] }
]);

print("Loaded " + db.books.countDocuments() + " books");
