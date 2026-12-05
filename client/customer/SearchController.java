package customer;

import javafx.collections.FXCollections;
import shared.Api;
import shared.Async;
import shared.Book;

public class SearchController {

	private final SearchView view;
	private final Cart cart;

	public SearchController(SearchView view, Cart cart) {
		this.view = view;
		this.cart = cart;

		view.searchButton.setOnAction(e -> search());
		view.addToCartButton.setOnAction(e -> addToCart());
		view.detailsButton.setOnAction(e -> showDetails());
	}

	public void search() {
		String keyword = view.searchField.getText().trim();
		view.statusLabel.setText("Searching...");
		Async.run(() -> Book.listFromJson(Api.get(Api.BOOK_URL + "/books/search?q=" + Api.encode(keyword))), books -> {
			view.resultsTable.setItems(FXCollections.observableArrayList(books));
			view.statusLabel.setText(books.size() + " book(s) found");
		}, error -> {
			view.statusLabel.setText("");
			Async.error(error);
		});
	}

	private Book selectedBook() {
		Book book = view.resultsTable.getSelectionModel().getSelectedItem();
		if (book == null) {
			Async.error("Select a book from the results first.");
		}
		return book;
	}

	private void addToCart() {
		Book book = selectedBook();
		if (book == null) {
			return;
		}
		int quantity = view.quantitySpinner.getValue();
		cart.add(book, quantity);
		view.statusLabel.setText("Added " + quantity + " x " + book.getTitle() + " to the cart");
	}

	private void showDetails() {
		Book selected = selectedBook();
		if (selected == null) {
			return;
		}
		Async.run(() -> Book.fromJson(Api.asMap(Api.get(Api.BOOK_URL + "/books/" + selected.getId()))), book -> {
			BookDetailView detailView = new BookDetailView(book);
			new BookDetailController(detailView, book, this::search);
			detailView.show(view.getRoot().getScene().getWindow());
		});
	}
}
