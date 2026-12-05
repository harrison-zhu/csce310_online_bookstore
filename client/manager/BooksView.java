package manager;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import shared.Book;

public class BooksView {

	private final VBox root = new VBox(10);

	final TableView<Book> booksTable = new TableView<>();
	final Button refreshButton = new Button("Refresh");
	final TextField titleField = new TextField();
	final TextField authorField = new TextField();
	final TextField priceField = new TextField();
	final TextField stockField = new TextField();
	final Button addButton = new Button("Add as new book");
	final Button updateButton = new Button("Update selected book");
	final Button clearButton = new Button("Clear");
	final Label statusLabel = new Label();

	public BooksView() {
		TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
		TableColumn<Book, String> titleCol = new TableColumn<>("Title");
		titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
		titleCol.setPrefWidth(300);
		TableColumn<Book, String> authorCol = new TableColumn<>("Author");
		authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
		authorCol.setPrefWidth(200);
		TableColumn<Book, String> priceCol = new TableColumn<>("Price");
		priceCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriceText()));
		TableColumn<Book, Integer> stockCol = new TableColumn<>("Stock");
		stockCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
		booksTable.getColumns().add(idCol);
		booksTable.getColumns().add(titleCol);
		booksTable.getColumns().add(authorCol);
		booksTable.getColumns().add(priceCol);
		booksTable.getColumns().add(stockCol);
		booksTable.setPlaceholder(new Label("No books"));
		VBox.setVgrow(booksTable, Priority.ALWAYS);

		titleField.setPrefWidth(300);
		authorField.setPrefWidth(300);
		priceField.setPrefWidth(100);
		stockField.setPrefWidth(100);

		GridPane form = new GridPane();
		form.setHgap(10);
		form.setVgap(8);
		form.add(new Label("Title"), 0, 0);
		form.add(titleField, 1, 0);
		form.add(new Label("Author"), 0, 1);
		form.add(authorField, 1, 1);
		form.add(new Label("Price"), 0, 2);
		form.add(priceField, 1, 2);
		form.add(new Label("Stock"), 0, 3);
		form.add(stockField, 1, 3);

		HBox buttons = new HBox(10, addButton, updateButton, clearButton);
		buttons.setAlignment(Pos.CENTER_LEFT);

		root.setPadding(new Insets(12));
		root.getChildren().addAll(refreshButton, booksTable, new Label("Book details"), form, buttons, statusLabel);
	}

	public void fillForm(Book book) {
		titleField.setText(book.getTitle());
		authorField.setText(book.getAuthor());
		priceField.setText(String.format("%.2f", book.getPrice()));
		stockField.setText(String.valueOf(book.getStock()));
	}

	public void clearForm() {
		titleField.clear();
		authorField.clear();
		priceField.clear();
		stockField.clear();
		booksTable.getSelectionModel().clearSelection();
	}

	public Parent getRoot() {
		return root;
	}
}
