package customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import shared.Book;

public class BookDetailView {

	private final Stage stage = new Stage();

	final ComboBox<Integer> ratingBox = new ComboBox<>();
	final TextField commentField = new TextField();
	final Button submitButton = new Button("Submit review");

	public BookDetailView(Book book) {
		Label title = new Label(book.getTitle());
		title.setFont(Font.font("System", FontWeight.BOLD, 18));
		Label author = new Label("by " + book.getAuthor());
		Label info = new Label(book.getPriceText() + "   |   " + book.getStock() + " in stock   |   " + book.getRatingText());

		ListView<String> reviewList = new ListView<>();
		for (Book.Review r : book.getReviews()) {
			String text = r.getUsername() + "  -  " + r.getRating() + "/5";
			if (!r.getComment().isBlank()) {
				text += "\n" + r.getComment();
			}
			reviewList.getItems().add(text);
		}
		reviewList.setPlaceholder(new Label("No reviews yet"));
		reviewList.setPrefHeight(220);

		ratingBox.getItems().addAll(5, 4, 3, 2, 1);
		ratingBox.setValue(5);
		commentField.setPromptText("Comment (optional)");
		commentField.setPrefWidth(260);
		HBox form = new HBox(10, new Label("Rating"), ratingBox, commentField, submitButton);
		form.setAlignment(Pos.CENTER_LEFT);

		VBox root = new VBox(10, title, author, info, new Label("Reviews"), reviewList, new Label("Write a review"), form);
		root.setPadding(new Insets(16));

		stage.setTitle(book.getTitle());
		stage.setScene(new Scene(root, 620, 460));
	}

	public void show(Window owner) {
		stage.initOwner(owner);
		stage.initModality(Modality.WINDOW_MODAL);
		stage.show();
	}

	public void close() {
		stage.close();
	}
}
