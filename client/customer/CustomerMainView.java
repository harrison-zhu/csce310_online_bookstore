package customer;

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

public class CustomerMainView {

	private final BorderPane root = new BorderPane();
	private final Tab cartTab;

	final Button logoutButton = new Button("Log out");

	public CustomerMainView(String username, SearchView searchView, CartView cartView) {
		Label welcome = new Label("Logged in as " + username);
		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);
		HBox topBar = new HBox(10, welcome, spacer, logoutButton);
		topBar.setAlignment(Pos.CENTER_LEFT);
		topBar.setPadding(new Insets(10, 12, 0, 12));

		Tab browseTab = new Tab("Browse books", searchView.getRoot());
		cartTab = new Tab("Cart", cartView.getRoot());
		TabPane tabs = new TabPane(browseTab, cartTab);
		tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

		root.setTop(topBar);
		root.setCenter(tabs);
	}

	public void setCartCount(int count) {
		cartTab.setText(count == 0 ? "Cart" : "Cart (" + count + ")");
	}

	public Parent getRoot() {
		return root;
	}
}
