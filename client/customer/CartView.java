package customer;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CartView {

	private final VBox root = new VBox(10);

	final TableView<CartItem> cartTable = new TableView<>();
	final Button removeButton = new Button("Remove selected");
	final Label totalLabel = new Label("Total: $0.00");
	final Button placeOrderButton = new Button("Place order");

	public CartView() {
		TableColumn<CartItem, String> titleCol = new TableColumn<>("Title");
		titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getTitle()));
		titleCol.setPrefWidth(280);
		TableColumn<CartItem, String> authorCol = new TableColumn<>("Author");
		authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getAuthor()));
		authorCol.setPrefWidth(180);
		TableColumn<CartItem, String> priceCol = new TableColumn<>("Price");
		priceCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getPriceText()));
		TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("Qty");
		qtyCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getQuantity()));
		TableColumn<CartItem, String> subtotalCol = new TableColumn<>("Subtotal");
		subtotalCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getSubtotal())));
		cartTable.getColumns().add(titleCol);
		cartTable.getColumns().add(authorCol);
		cartTable.getColumns().add(priceCol);
		cartTable.getColumns().add(qtyCol);
		cartTable.getColumns().add(subtotalCol);
		cartTable.setPlaceholder(new Label("Your cart is empty"));
		VBox.setVgrow(cartTable, Priority.ALWAYS);

		totalLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);
		HBox actions = new HBox(10, removeButton, spacer, totalLabel, placeOrderButton);
		actions.setAlignment(Pos.CENTER_LEFT);

		root.setPadding(new Insets(12));
		root.getChildren().addAll(cartTable, actions);
	}

	public Parent getRoot() {
		return root;
	}
}
