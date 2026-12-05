package customer;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import shared.Book;

public class SearchView {

	private final VBox root = new VBox(10);

	final TextField searchField = new TextField();
	final Button searchButton = new Button("Search");
	final TableView<Book> resultsTable = new TableView<>();
	final Spinner<Integer> quantitySpinner = new Spinner<>(1, 99, 1);
	final Button addToCartButton = new Button("Add to cart");
	final Button detailsButton = new Button("Details and reviews");
	final Label statusLabel = new Label();

	public SearchView() {
		searchField.setPromptText("Search by title or author");
		searchField.setPrefWidth(320);
		searchButton.setDefaultButton(true);

		TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
		TableColumn<Book, String> titleCol = new TableColumn<>("Title");
		titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
		titleCol.setPrefWidth(260);
		TableColumn<Book, String> authorCol = new TableColumn<>("Author");
		authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
		authorCol.setPrefWidth(180);
		TableColumn<Book, String> priceCol = new TableColumn<>("Price");
		priceCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPriceText()));
		TableColumn<Book, Integer> stockCol = new TableColumn<>("In stock");
		stockCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
		TableColumn<Book, String> ratingCol = new TableColumn<>("Rating");
		ratingCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRatingText()));
		ratingCol.setPrefWidth(120);
		resultsTable.getColumns().add(idCol);
		resultsTable.getColumns().add(titleCol);
		resultsTable.getColumns().add(authorCol);
		resultsTable.getColumns().add(priceCol);
		resultsTable.getColumns().add(stockCol);
		resultsTable.getColumns().add(ratingCol);
		resultsTable.setPlaceholder(new Label("No books found"));
		VBox.setVgrow(resultsTable, Priority.ALWAYS);

		quantitySpinner.setPrefWidth(80);

		HBox searchBar = new HBox(10, searchField, searchButton);
		searchBar.setAlignment(Pos.CENTER_LEFT);
		HBox actions = new HBox(10, new Label("Quantity"), quantitySpinner, addToCartButton, detailsButton);
		actions.setAlignment(Pos.CENTER_LEFT);

		root.setPadding(new Insets(12));
		root.getChildren().addAll(searchBar, resultsTable, actions, statusLabel);
	}

	public Parent getRoot() {
		return root;
	}
}
