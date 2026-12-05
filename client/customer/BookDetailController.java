package customer;

import shared.Api;
import shared.Async;
import shared.Book;

public class BookDetailController {

	private final BookDetailView view;
	private final Book book;
	private final Runnable onReviewAdded;

	public BookDetailController(BookDetailView view, Book book, Runnable onReviewAdded) {
		this.view = view;
		this.book = book;
		this.onReviewAdded = onReviewAdded;
		view.submitButton.setOnAction(e -> submitReview());
	}

	private void submitReview() {
		int rating = view.ratingBox.getValue();
		String comment = view.commentField.getText().trim();
		String json = "{\"rating\": " + rating + ", \"comment\": " + Api.quote(comment) + "}";

		view.submitButton.setDisable(true);
		Async.run(() -> Api.post(Api.BOOK_URL + "/books/" + book.getId() + "/reviews", json), result -> {
			view.close();
			Async.info("Review added", "Thanks, your review of " + book.getTitle() + " was added.");
			onReviewAdded.run();
		}, error -> {
			view.submitButton.setDisable(false);
			Async.error(error);
		});
	}
}
