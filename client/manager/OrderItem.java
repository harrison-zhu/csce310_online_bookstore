package manager;

import shared.Api;

import java.util.Map;

public class OrderItem {

	private final int bookId;
	private final String title;
	private final String author;
	private final double unitPrice;
	private final int quantity;
	private final double subtotal;

	public OrderItem(Map<String, Object> json) {
		bookId = Api.integer(json, "book_id");
		title = Api.str(json, "title");
		author = Api.str(json, "author");
		unitPrice = Api.num(json, "unit_price");
		quantity = Api.integer(json, "quantity");
		subtotal = Api.num(json, "subtotal");
	}

	public int getBookId() {
		return bookId;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public double getUnitPrice() {
		return unitPrice;
	}

	public int getQuantity() {
		return quantity;
	}

	public double getSubtotal() {
		return subtotal;
	}
}
