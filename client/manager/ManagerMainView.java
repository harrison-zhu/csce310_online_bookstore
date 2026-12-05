package manager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class ManagerMainView {

	private final BorderPane root = new BorderPane();

	final Button logoutButton = new Button("Log out");

	public ManagerMainView(String username, OrdersView ordersView, BooksView booksView) {
		Label welcome = new Label("Logged in as " + username + " (manager)");
		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);
		HBox topBar = new HBox(10, welcome, spacer, logoutButton);
		topBar.setAlignment(Pos.CENTER_LEFT);
		topBar.setPadding(new Insets(10, 12, 0, 12));

		TabPane tabs = new TabPane(new Tab("Orders", ordersView.getRoot()), new Tab("Books", booksView.getRoot()));
		tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

		root.setTop(topBar);
		root.setCenter(tabs);
	}

	public Parent getRoot() {
		return root;
	}
}
