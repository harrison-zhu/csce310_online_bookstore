package customer;

import shared.Api;
import shared.Async;
import shared.Session;

public class SignupController {

	private final SignupView view;
	private final Runnable onSignedUp;

	public SignupController(SignupView view, Runnable onSignedUp, Runnable onBack) {
		this.view = view;
		this.onSignedUp = onSignedUp;
		view.createButton.setOnAction(e -> signup());
		view.backButton.setOnAction(e -> onBack.run());
	}

	private void signup() {
		String username = view.usernameField.getText().trim();
		String email = view.emailField.getText().trim();
		String password = view.passwordField.getText();
		String confirm = view.confirmField.getText();

		if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
			view.messageLabel.setText("Fill in every field.");
			return;
		}
		if (!password.equals(confirm)) {
			view.messageLabel.setText("Passwords do not match.");
			return;
		}
		if (password.length() < 6) {
			view.messageLabel.setText("Password must be at least 6 characters.");
			return;
		}

		view.createButton.setDisable(true);
		view.messageLabel.setText("Creating account...");
		Async.run(() -> Api.register(username, email, password), user -> {
			Session.start(user);
			onSignedUp.run();
		}, error -> {
			view.createButton.setDisable(false);
			view.messageLabel.setText(error);
		});
	}
}
