package manager;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class OrdersView {

	private final VBox root = new VBox(10);

	final TableView<Order> ordersTable = new TableView<>();
	final TableView<OrderItem> itemsTable = new TableView<>();
	final Button refreshButton = new Button("Refresh");
	final Button markPaidButton = new Button("Mark as Paid");
	final Button markPendingButton = new Button("Mark as Pending");
	final Button viewBillButton = new Button("Open bill");
	final Label statusLabel = new Label();

	public OrdersView() {
		TableColumn<Order, Integer> idCol = new TableColumn<>("Order ID");
		idCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
		TableColumn<Order, Integer> userCol = new TableColumn<>("User ID");
		userCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getUserId()));
		TableColumn<Order, String> dateCol = new TableColumn<>("Date");
		dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt()));
		dateCol.setPrefWidth(170);
		TableColumn<Order, Integer> countCol = new TableColumn<>("Items");
		countCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getItems().size()));
		TableColumn<Order, String> totalCol = new TableColumn<>("Total");
		totalCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getTotal())));
		TableColumn<Order, String> statusCol = new TableColumn<>("Payment status");
		statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentStatus()));
		statusCol.setPrefWidth(130);
		ordersTable.getColumns().add(idCol);
		ordersTable.getColumns().add(userCol);
		ordersTable.getColumns().add(dateCol);
		ordersTable.getColumns().add(countCol);
		ordersTable.getColumns().add(totalCol);
		ordersTable.getColumns().add(statusCol);
		ordersTable.setPlaceholder(new Label("No orders"));

		TableColumn<OrderItem, Integer> bookCol = new TableColumn<>("Book ID");
		bookCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getBookId()));
		TableColumn<OrderItem, String> titleCol = new TableColumn<>("Title");
		titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
		titleCol.setPrefWidth(260);
		TableColumn<OrderItem, String> authorCol = new TableColumn<>("Author");
		authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
		authorCol.setPrefWidth(180);
		TableColumn<OrderItem, String> priceCol = new TableColumn<>("Price");
		priceCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getUnitPrice())));
		TableColumn<OrderItem, Integer> qtyCol = new TableColumn<>("Qty");
		qtyCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getQuantity()));
		TableColumn<OrderItem, String> subtotalCol = new TableColumn<>("Subtotal");
		subtotalCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getSubtotal())));
		itemsTable.getColumns().add(bookCol);
		itemsTable.getColumns().add(titleCol);
		itemsTable.getColumns().add(authorCol);
		itemsTable.getColumns().add(priceCol);
		itemsTable.getColumns().add(qtyCol);
		itemsTable.getColumns().add(subtotalCol);
		itemsTable.setPlaceholder(new Label("Select an order to see its items"));

		VBox itemsBox = new VBox(6, new Label("Items in selected order"), itemsTable);
		VBox.setVgrow(itemsTable, Priority.ALWAYS);
		SplitPane split = new SplitPane(ordersTable, itemsBox);
		split.setOrientation(Orientation.VERTICAL);
		split.setDividerPositions(0.55);
		VBox.setVgrow(split, Priority.ALWAYS);

		HBox actions = new HBox(10, refreshButton, markPaidButton, markPendingButton, viewBillButton);
		actions.setAlignment(Pos.CENTER_LEFT);

		root.setPadding(new Insets(12));
		root.getChildren().addAll(actions, split, statusLabel);
	}

	public Parent getRoot() {
		return root;
	}
}
