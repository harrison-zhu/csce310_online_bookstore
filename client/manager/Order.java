package manager;

import shared.Api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Order {

	private final int id;
	private final int userId;
	private final String createdAt;
	private final double total;
	private final String paymentStatus;
	private final List<OrderItem> items = new ArrayList<>();

	public Order(Map<String, Object> json) {
		id = Api.integer(json, "order_id");
		userId = Api.integer(json, "user_id");
		createdAt = Api.str(json, "created_at");
		total = Api.num(json, "total");
		paymentStatus = Api.str(json, "payment_status");
		for (Map<String, Object> item : Api.asList(json.get("items"))) {
			items.add(new OrderItem(item));
		}
	}

	public static List<Order> listFromJson(Object json) {
		List<Order> orders = new ArrayList<>();
		for (Map<String, Object> o : Api.asList(json)) {
			orders.add(new Order(o));
		}
		return orders;
	}

	public int getId() {
		return id;
	}

	public int getUserId() {
		return userId;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public double getTotal() {
		return total;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public List<OrderItem> getItems() {
		return items;
	}
}
