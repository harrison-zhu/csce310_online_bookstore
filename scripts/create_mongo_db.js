db = db.getSiblingDB("bookstore");

db.createCollection("books");
db.books.createIndex({ title: "text", author: "text" });

print("bookstore.books created");