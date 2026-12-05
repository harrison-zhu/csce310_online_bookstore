package customer;

import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.scene.Scene;
import javafx.stage.Stage;
import shared.Api;
import shared.Async;
import shared.LoginController;
import shared.LoginView;
import shared.Session;

public class CustomerApp extends Application {

	private Scene scene;

	@Override
	public void start(Stage stage) {
		LoginView loginView = new LoginView("Customer login");
		new LoginController(loginView, "customer", this::showMain);

		scene = new Scene(loginView.getRoot(), 950, 650);
		stage.setTitle("Online Bookstore - Customer");
		stage.setScene(scene);
		stage.show();
	}

	private void showLogin() {
		LoginView loginView = new LoginView("Customer login");
		new LoginController(loginView, "customer", this::showMain);
		scene.setRoot(loginView.getRoot());
	}

	private void showMain() {
		Cart cart = new Cart();

		SearchView searchView = new SearchView();
		SearchController searchController = new SearchController(searchView, cart);

		CartView cartView = new CartView();
		new CartController(cartView, cart, searchController::search);

		CustomerMainView mainView = new CustomerMainView(Session.username(), searchView, cartView);
		cart.getItems().addListener((ListChangeListener<CartItem>) change -> mainView.setCartCount(cart.count()));
		mainView.logoutButton.setOnAction(e -> logout());

		scene.setRoot(mainView.getRoot());
		searchController.search();
	}

	private void logout() {
		Async.run(() -> {
			Api.logout();
			return null;
		}, ignored -> {
			Session.end();
			showLogin();
		});
	}

	public static void main(String[] args) {
		launch(args);
	}
}
