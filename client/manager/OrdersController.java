package manager;

import javafx.application.HostServices;
import javafx.collections.FXCollections;
import shared.Api;
import shared.Async;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class OrdersController {

	private final OrdersView view;
	private final HostServices hostServices;

	public OrdersController(OrdersView view, HostServices hostServices) {
		this.view = view;
		this.hostServices = hostServices;

		view.refreshButton.setOnAction(e -> load(null));
		view.markPaidButton.setOnAction(e -> setStatus("Paid"));
		view.markPendingButton.setOnAction(e -> setStatus("Pending"));
		view.viewBillButton.setOnAction(e -> openBill());
		view.ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, order) ->
			view.itemsTable.setItems(order == null ? FXCollections.observableArrayList() : FXCollections.observableArrayList(order.getItems())));
	}

	public void load(String message) {
		view.statusLabel.setText("Loading orders...");
		Async.run(() -> Order.listFromJson(Api.get(Api.ORDER_URL + "/orders")), orders -> {
			view.ordersTable.setItems(FXCollections.observableArrayList(orders));
			view.statusLabel.setText(message != null ? message : orders.size() + " order(s)");
		}, error -> {
			view.statusLabel.setText("");
			Async.error(error);
		});
	}

	private Order selectedOrder() {
		Order order = view.ordersTable.getSelectionModel().getSelectedItem();
		if (order == null) {
			Async.error("Select an order first.");
		}
		return order;
	}

	private void setStatus(String status) {
		Order order = selectedOrder();
		if (order == null) {
			return;
		}
		String json = "{\"payment_status\": " + Api.quote(status) + "}";
		Async.run(() -> Api.put(Api.ORDER_URL + "/orders/" + order.getId() + "/status", json),
			result -> load("Order " + order.getId() + " marked as " + status));
	}

	private void openBill() {
		Order order = selectedOrder();
		if (order == null) {
			return;
		}
		Async.run(() -> {
			String html = Api.getText(Api.ORDER_URL + "/orders/" + order.getId() + "/bill");
			File file = File.createTempFile("bill_" + order.getId() + "_", ".html");
			Files.writeString(file.toPath(), html, StandardCharsets.UTF_8);
			return file;
		}, file -> hostServices.showDocument(file.toURI().toString()));
	}
}
