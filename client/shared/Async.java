package shared;

import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Async {

	public static <T> void run(Callable<T> work, Consumer<T> onSuccess) {
		run(work, onSuccess, Async::error);
	}

	public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<String> onError) {
		Task<T> task = new Task<>() {
			@Override
			protected T call() throws Exception {
				return work.call();
			}
		};
		task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
		task.setOnFailed(e -> {
			Throwable error = task.getException();
			onError.accept(error == null || error.getMessage() == null ? "Something went wrong" : error.getMessage());
		});
		Thread thread = new Thread(task);
		thread.setDaemon(true);
		thread.start();
	}

	public static void error(String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR, message);
		alert.setHeaderText(null);
		alert.setTitle("Error");
		alert.showAndWait();
	}

	public static void info(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
		alert.setHeaderText(null);
		alert.setTitle(title);
		alert.showAndWait();
	}

	public static boolean confirm(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
		alert.setHeaderText(null);
		alert.setTitle(title);
		Optional<ButtonType> result = alert.showAndWait();
		return result.isPresent() && result.get() == ButtonType.OK;
	}
}
