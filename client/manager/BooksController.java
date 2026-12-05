package manager;

import javafx.collections.FXCollections;
import shared.Api;
import shared.Async;
import shared.Book;

public class BooksController {

	private final BooksView view;

	public BooksController(BooksView view) {
		this.view = view;

		view.refreshButton.setOnAction(e -> load(null));
		view.addButton.setOnAction(e -> save(false));
		view.updateButton.setOnAction(e -> save(true));
		view.clearButton.setOnAction(e -> view.clearForm());
		view.booksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldBook, book) -> {
			if (book != null) {
				view.fillForm(book);
			}
		});
	}

	public void load(String message) {
		view.statusLabel.setText("Loading books...");
		Async.run(() -> Book.listFromJson(Api.get(Api.BOOK_URL + "/books/search?q=")), books -> {
			view.booksTable.setItems(FXCollections.observableArrayList(books));
			view.statusLabel.setText(message != null ? message : books.size() + " book(s)");
		}, error -> {
			view.statusLabel.setText("");
			Async.error(error);
		});
	}

	private void save(boolean update) {
		String title = view.titleField.getText().trim();
		String author = view.authorField.getText().trim();
		double price;
		int stock;
		try {
			price = Double.parseDouble(view.priceField.getText().trim());
			stock = Integer.parseInt(view.stockField.getText().trim());
		} catch (NumberFormatException e) {
			Async.error("Price must be a number and stock must be a whole number.");
			return;
		}
		if (title.isEmpty() || author.isEmpty() || price < 0 || stock < 0) {
			Async.error("Title and author are required, and price and stock cannot be negative.");
			return;
		}

		String json = "{\"title\": " + Api.quote(title) + ", \"author\": " + Api.quote(author)
			+ ", \"price\": " + price + ", \"stock\": " + stock + "}";

		if (update) {
			Book selected = view.booksTable.getSelectionModel().getSelectedItem();
			if (selected == null) {
				Async.error("Select the book to update in the table first.");
				return;
			}
			Async.run(() -> Api.put(Api.BOOK_URL + "/books/" + selected.getId(), json),
				result -> load("Updated book " + selected.getId() + ": " + title));
		} else {
			Async.run(() -> Book.fromJson(Api.asMap(Api.post(Api.BOOK_URL + "/books", json))), book -> {
				view.clearForm();
				load("Added book " + book.getId() + ": " + book.getTitle());
			});
		}
	}
}
