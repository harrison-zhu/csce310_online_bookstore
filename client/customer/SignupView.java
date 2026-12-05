package customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SignupView {

	private final GridPane root = new GridPane();

	final TextField usernameField = new TextField();
	final TextField emailField = new TextField();
	final PasswordField passwordField = new PasswordField();
	final PasswordField confirmField = new PasswordField();
	final Button createButton = new Button("Create account");
	final Button backButton = new Button("Back to login");
	final Label messageLabel = new Label();

	public SignupView() {
		Label title = new Label("Create a customer account");
		title.setFont(Font.font("System", FontWeight.BOLD, 20));
		messageLabel.setStyle("-fx-text-fill: #b00020;");
		createButton.setDefaultButton(true);
		usernameField.setPromptText("3-50 letters, numbers or _");
		emailField.setPromptText("you@example.com");
		passwordField.setPromptText("At least 6 characters");

		root.setAlignment(Pos.CENTER);
		root.setHgap(10);
		root.setVgap(12);
		root.setPadding(new Insets(30));
		root.add(title, 0, 0, 2, 1);
		root.add(new Label("Username"), 0, 1);
		root.add(usernameField, 1, 1);
		root.add(new Label("Email"), 0, 2);
		root.add(emailField, 1, 2);
		root.add(new Label("Password"), 0, 3);
		root.add(passwordField, 1, 3);
		root.add(new Label("Confirm password"), 0, 4);
		root.add(confirmField, 1, 4);
		root.add(new HBox(10, createButton, backButton), 1, 5);
		root.add(messageLabel, 0, 6, 2, 1);
	}

	public Parent getRoot() {
		return root;
	}
}
