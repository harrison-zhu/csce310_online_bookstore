package customer;

import javafx.collections.ListChangeListener;
import shared.Api;
import shared.Async;
import shared.Session;

import java.util.Map;

public class CartController {

	private final CartView view;
	private final Cart cart;
	private final Runnable onOrderPlaced;

	public CartController(CartView view, Cart cart, Runnable onOrderPlaced) {
		this.view = view;
		this.cart = cart;
		this.onOrderPlaced = onOrderPlaced;

		view.cartTable.setItems(cart.getItems());
		cart.getItems().addListener((ListChangeListener<CartItem>) change -> updateTotal());
		view.removeButton.setOnAction(e -> removeSelected());
		view.placeOrderButton.setOnAction(e -> placeOrder());
	}

	private void updateTotal() {
		view.totalLabel.setText(String.format("Total: $%.2f", cart.total()));
	}

	private void removeSelected() {
		CartItem item = view.cartTable.getSelectionModel().getSelectedItem();
		if (item == null) {
			Async.error("Select an item in the cart to remove.");
			return;
		}
		cart.remove(item);
	}

	private void placeOrder() {
		if (cart.isEmpty()) {
			Async.error("Your cart is empty.");
			return;
		}
		if (!Async.confirm("Confirm order", String.format("Place an order for %d book(s), total $%.2f?", cart.count(), cart.total()))) {
			return;
		}

		String json = cart.toOrderJson();
		view.placeOrderButton.setDisable(true);
		Async.run(() -> Api.asMap(Api.post(Api.ORDER_URL + "/orders", json)), order -> {
			view.placeOrderButton.setDisable(false);
			cart.clear();
			Async.info("Order placed", billSummary(order));
			onOrderPlaced.run();
		}, error -> {
			view.placeOrderButton.setDisable(false);
			Async.error(error);
		});
	}

	private String billSummary(Map<String, Object> order) {
		StringBuilder sb = new StringBuilder();
		sb.append("Order ID: ").append(Api.integer(order, "order_id")).append("\n");
		sb.append("Date: ").append(Api.str(order, "created_at")).append("\n\n");
		for (Map<String, Object> item : Api.asList(order.get("items"))) {
			sb.append(String.format("%s  x%d   $%.2f%n", Api.str(item, "title"), Api.integer(item, "quantity"), Api.num(item, "subtotal")));
		}
		sb.append(String.format("%nTotal due: $%.2f%n", Api.num(order, "total")));
		sb.append("Payment status: ").append(Api.str(order, "payment_status")).append("\n");
		if (Boolean.TRUE.equals(order.get("email_sent"))) {
			sb.append("\nA copy of the bill was emailed to ").append(Session.email());
		}
		return sb.toString();
	}
}
