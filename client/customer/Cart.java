package customer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import shared.Book;

public class Cart {

	private final ObservableList<CartItem> items = FXCollections.observableArrayList();

	public ObservableList<CartItem> getItems() {
		return items;
	}

	public void add(Book book, int quantity) {
		for (int i = 0; i < items.size(); i++) {
			CartItem existing = items.get(i);
			if (existing.getBook().getId() == book.getId()) {
				items.set(i, new CartItem(book, existing.getQuantity() + quantity));
				return;
			}
		}
		items.add(new CartItem(book, quantity));
	}

	public void remove(CartItem item) {
		items.remove(item);
	}

	public void clear() {
		items.clear();
	}

	public boolean isEmpty() {
		return items.isEmpty();
	}

	public int count() {
		int count = 0;
		for (CartItem item : items) {
			count += item.getQuantity();
		}
		return count;
	}

	public double total() {
		double total = 0;
		for (CartItem item : items) {
			total += item.getSubtotal();
		}
		return total;
	}

	public String toOrderJson() {
		StringBuilder sb = new StringBuilder("{\"items\": [");
		for (int i = 0; i < items.size(); i++) {
			CartItem item = items.get(i);
			if (i > 0) {
				sb.append(", ");
			}
			sb.append("{\"book_id\": ").append(item.getBook().getId()).append(", \"quantity\": ").append(item.getQuantity()).append("}");
		}
		return sb.append("]}").toString();
	}
}
