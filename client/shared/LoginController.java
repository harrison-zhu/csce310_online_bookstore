package shared;

public class LoginController {

	private final LoginView view;
	private final String requiredRole;
	private final Runnable onLogin;

	public LoginController(LoginView view, String requiredRole, Runnable onLogin) {
		this.view = view;
		this.requiredRole = requiredRole;
		this.onLogin = onLogin;
		view.loginButton.setOnAction(e -> login());
	}

	private void login() {
		String username = view.usernameField.getText().trim();
		String password = view.passwordField.getText();
		if (username.isEmpty() || password.isEmpty()) {
			view.messageLabel.setText("Enter your username and password.");
			return;
		}

		view.loginButton.setDisable(true);
		view.messageLabel.setText("Logging in...");
		Async.run(() -> Api.login(username, password), user -> {
			view.loginButton.setDisable(false);
			view.passwordField.clear();
			if (!requiredRole.equals(Api.str(user, "role"))) {
				Async.run(() -> {
					Api.logout();
					return null;
				}, ignored -> {});
				view.messageLabel.setText("This app is for " + requiredRole + "s only.");
				return;
			}
			view.messageLabel.setText("");
			Session.start(user);
			onLogin.run();
		}, error -> {
			view.loginButton.setDisable(false);
			view.messageLabel.setText(error);
		});
	}
}
