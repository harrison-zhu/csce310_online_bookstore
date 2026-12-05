package manager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import shared.Api;
import shared.Async;
import shared.LoginController;
import shared.LoginView;
import shared.Session;

public class ManagerApp extends Application {

	private Scene scene;

	@Override
	public void start(Stage stage) {
		LoginView loginView = new LoginView("Manager login");
		new LoginController(loginView, "manager", this::showMain);

		scene = new Scene(loginView.getRoot(), 1000, 680);
		stage.setTitle("Online Bookstore - Manager");
		stage.setScene(scene);
		stage.setOnCloseRequest(e -> Api.logout());
		stage.show();
	}

	private void showLogin() {
		LoginView loginView = new LoginView("Manager login");
		new LoginController(loginView, "manager", this::showMain);
		scene.setRoot(loginView.getRoot());
	}

	private void showMain() {
		OrdersView ordersView = new OrdersView();
		OrdersController ordersController = new OrdersController(ordersView, getHostServices());

		BooksView booksView = new BooksView();
		BooksController booksController = new BooksController(booksView);

		ManagerMainView mainView = new ManagerMainView(Session.username(), ordersView, booksView);
		mainView.logoutButton.setOnAction(e -> logout());

		scene.setRoot(mainView.getRoot());
		ordersController.load(null);
		booksController.load(null);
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
