package shared;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginView {

	private final GridPane root = new GridPane();

	final TextField usernameField = new TextField();
	final PasswordField passwordField = new PasswordField();
	final Button loginButton = new Button("Log in");
	final Label messageLabel = new Label();
	private final Button signupButton = new Button("Create an account");

	public LoginView(String heading) {
		Label title = new Label(heading);
		title.setFont(Font.font("System", FontWeight.BOLD, 20));
		messageLabel.setStyle("-fx-text-fill: #b00020;");
		loginButton.setDefaultButton(true);
		usernameField.setPromptText("Username");
		passwordField.setPromptText("Password");

		root.setAlignment(Pos.CENTER);
		root.setHgap(10);
		root.setVgap(12);
		root.setPadding(new Insets(30));
		root.add(title, 0, 0, 2, 1);
		root.add(new Label("Username"), 0, 1);
		root.add(usernameField, 1, 1);
		root.add(new Label("Password"), 0, 2);
		root.add(passwordField, 1, 2);
		root.add(loginButton, 1, 3);
		root.add(messageLabel, 0, 4, 2, 1);
	}

	public void enableSignup(Runnable onSignup) {
		signupButton.setOnAction(e -> onSignup.run());
		root.add(signupButton, 1, 5);
	}

	public Parent getRoot() {
		return root;
	}
}
