package shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Book {

	public static class Review {
		private final String username;
		private final int rating;
		private final String comment;

		public Review(String username, int rating, String comment) {
			this.username = username;
			this.rating = rating;
			this.comment = comment;
		}

		public String getUsername() {
			return username;
		}

		public int getRating() {
			return rating;
		}

		public String getComment() {
			return comment;
		}
	}

	private final int id;
	private final String title;
	private final String author;
	private final double price;
	private final int stock;
	private final Double avgRating;
	private final int reviewCount;
	private final List<Review> reviews;

	public Book(int id, String title, String author, double price, int stock, Double avgRating, int reviewCount, List<Review> reviews) {
		this.id = id;
		this.title = title;
		this.author = author;
		this.price = price;
		this.stock = stock;
		this.avgRating = avgRating;
		this.reviewCount = reviewCount;
		this.reviews = reviews;
	}

	public static Book fromJson(Map<String, Object> json) {
		Object avg = json.get("avg_rating");
		List<Review> reviews = new ArrayList<>();
		for (Map<String, Object> r : Api.asList(json.get("reviews"))) {
			String comment = Api.str(r, "comment");
			reviews.add(new Review(Api.str(r, "username"), Api.integer(r, "rating"), comment == null ? "" : comment));
		}
		return new Book(
			Api.integer(json, "book_id"),
			Api.str(json, "title"),
			Api.str(json, "author"),
			Api.num(json, "price"),
			Api.integer(json, "stock"),
			avg instanceof Number n ? n.doubleValue() : null,
			Api.integer(json, "review_count"),
			reviews
		);
	}

	public static List<Book> listFromJson(Object json) {
		List<Book> books = new ArrayList<>();
		for (Map<String, Object> b : Api.asList(json)) {
			books.add(fromJson(b));
		}
		return books;
	}

	public int getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public double getPrice() {
		return price;
	}

	public int getStock() {
		return stock;
	}

	public Double getAvgRating() {
		return avgRating;
	}

	public int getReviewCount() {
		return reviewCount;
	}

	public List<Review> getReviews() {
		return reviews;
	}

	public String getPriceText() {
		return String.format("$%.2f", price);
	}

	public String getRatingText() {
		return avgRating == null ? "No ratings" : String.format("%.1f / 5 (%d)", avgRating, reviewCount);
	}
}
