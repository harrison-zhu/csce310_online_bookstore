import re
from datetime import datetime, timezone

import requests
from flask import Flask, g, jsonify, request
from pymongo import MongoClient, ReturnDocument

USER_SERVICE = "http://localhost:8001"
PORT = 8002

# Connect to MongoDB database for book information
app = Flask(__name__)
books = MongoClient("mongodb://localhost:27017")["bookstore"]["books"]

# Check that token is valid for current session
def require_auth(role=None):
	def decorator(f):
		def wrapper(*args, **kwargs):
			token = request.headers.get("Authorization", "")
			try:
				r = requests.get(f"{USER_SERVICE}/auth/validate", headers={"Authorization": token}, timeout=3)
			except requests.RequestException:
				return jsonify(error="User service unavailable"), 503
			if r.status_code != 200:
				return jsonify(error="Not authenticated"), 401
			g.user = r.json()
			if role and g.user["role"] != role:
				return jsonify(error="Forbidden"), 403
			return f(*args, **kwargs)
		wrapper.__name__ = f.__name__
		return wrapper
	return decorator

# Get a dictionary of book information
def summary(book):
	reviews = book.get("reviews", [])
	ratings = [r["rating"] for r in reviews]
	return {
		"book_id": book["_id"],
		"title": book["title"],
		"author": book["author"],
		"price": book["price"],
		"stock": book["stock"],
		"avg_rating": round(sum(ratings) / len(ratings), 1) if ratings else None,
		"review_count": len(reviews),
	}

# Get information of the reviews of a specific book
def detail(book):
	result = summary(book)
	result["reviews"] = [
		{
			"username": r["username"],
			"rating": r["rating"],
			"comment": r.get("comment", ""),
			"created_at": r["created_at"].isoformat() if isinstance(r["created_at"], datetime) else r["created_at"],
		}
		for r in book.get("reviews", [])
	]
	return result

# Check that the book fields are valid
def valid_book_fields(data, partial):
	fields = {}
	for key in ("title", "author"):
		if key in data:
			if not isinstance(data[key], str) or not data[key].strip():
				return None, f"{key} must be a non-empty string"
			fields[key] = data[key].strip()
	if "price" in data:
		if not isinstance(data["price"], (int, float)) or isinstance(data["price"], bool) or data["price"] < 0:
			return None, "price must be a non-negative number"
		fields["price"] = round(float(data["price"]), 2)
	if "stock" in data:
		if not isinstance(data["stock"], int) or isinstance(data["stock"], bool) or data["stock"] < 0:
			return None, "stock must be a non-negative integer"
		fields["stock"] = data["stock"]
	if not partial:
		missing = [k for k in ("title", "author", "price", "stock") if k not in fields]
		if missing:
			return None, "missing fields: " + ", ".join(missing)
	if partial and not fields:
		return None, "nothing to update"
	return fields, None

# GET search for book based on title or author
@app.get("/books/search")
@require_auth()
def search_books():
	keyword = request.args.get("q", "").strip()
	query = {}
	if keyword:
		pattern = re.compile(re.escape(keyword), re.IGNORECASE)
		query = {"$or": [{"title": pattern}, {"author": pattern}]}
	return jsonify([summary(b) for b in books.find(query).sort("title", 1)])

# GET search based on the book_id
@app.get("/books/<int:book_id>")
@require_auth()
def get_book(book_id):
	book = books.find_one({"_id": book_id})
	if not book:
		return jsonify(error="Book not found"), 404
	return jsonify(detail(book))

# POST: insert a new book as manager
@app.post("/books")
@require_auth(role="manager")
def add_book():
	fields, err = valid_book_fields(request.get_json(silent=True) or {}, partial=False)
	if err:
		return jsonify(error=err), 400
	last = books.find_one(sort=[("_id", -1)])
	fields["_id"] = (last["_id"] + 1) if last else 1
	fields["reviews"] = []
	books.insert_one(fields)
	return jsonify(summary(fields)), 201

# POST: alter the information of a book as the manager
@app.put("/books/<int:book_id>")
@require_auth(role="manager")
def update_book(book_id):
	fields, err = valid_book_fields(request.get_json(silent=True) or {}, partial=True)
	if err:
		return jsonify(error=err), 400
	book = books.find_one_and_update({"_id": book_id}, {"$set": fields}, return_document=ReturnDocument.AFTER)
	if not book:
		return jsonify(error="Book not found"), 404
	return jsonify(summary(book))

# POST: Make a new review about a specific book
@app.post("/books/<int:book_id>/reviews")
@require_auth(role="customer")
def add_review(book_id):
	data = request.get_json(silent=True) or {}
	rating = data.get("rating")
	comment = data.get("comment", "")
	if not isinstance(rating, int) or isinstance(rating, bool) or not 1 <= rating <= 5:
		return jsonify(error="rating must be an integer from 1 to 5"), 400
	if not isinstance(comment, str):
		return jsonify(error="comment must be a string"), 400
	review = {
		"user_id": g.user["user_id"],
		"username": g.user["username"],
		"rating": rating,
		"comment": comment.strip(),
		"created_at": datetime.now(timezone.utc),
	}
	result = books.update_one(
		{"_id": book_id, "reviews.user_id": {"$ne": g.user["user_id"]}},
		{"$push": {"reviews": review}},
	)
	if result.matched_count == 0:
		if not books.find_one({"_id": book_id}):
			return jsonify(error="Book not found"), 404
		return jsonify(error="You have already reviewed this book"), 409
	return jsonify(detail(books.find_one({"_id": book_id}))), 201

# POST: Insert purhcase information from a customer for a book
@app.post("/books/purchase")
@require_auth(role="customer")
def purchase_books():
	items = (request.get_json(silent=True) or {}).get("items")
	if not isinstance(items, list) or not items:
		return jsonify(error="items must be a non-empty list"), 400

	quantities = {}
	for item in items:
		book_id = item.get("book_id") if isinstance(item, dict) else None
		quantity = item.get("quantity", 1) if isinstance(item, dict) else None
		if not isinstance(book_id, int) or not isinstance(quantity, int) or isinstance(quantity, bool) or quantity < 1:
			return jsonify(error="each item needs an integer book_id and a positive integer quantity"), 400
		quantities[book_id] = quantities.get(book_id, 0) + quantity

	taken = []
	purchased = []
	for book_id, quantity in quantities.items():
		book = books.find_one_and_update(
			{"_id": book_id, "stock": {"$gte": quantity}},
			{"$inc": {"stock": -quantity}},
		)
		if not book:
			for done_id, done_qty in taken:
				books.update_one({"_id": done_id}, {"$inc": {"stock": done_qty}})
			exists = books.find_one({"_id": book_id})
			if not exists:
				return jsonify(error=f"Book {book_id} not found"), 404
			return jsonify(error=f"Not enough stock for '{exists['title']}' (only {exists['stock']} left)"), 409
		taken.append((book_id, quantity))
		purchased.append({
			"book_id": book_id,
			"title": book["title"],
			"author": book["author"],
			"unit_price": book["price"],
			"quantity": quantity,
		})
	return jsonify(purchased)


if __name__ == "__main__":
	app.run(port=PORT, threaded=True)
