import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class user_service {
	// Set up database information
	private static final String DB_URL = "jdbc:mysql://localhost:3306/users_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "";
	private static final int PORT = 8001;

	private static final SecureRandom RANDOM = new SecureRandom();

	public static void main(String[] args) throws IOException {
		HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
		server.createContext("/auth/login", exchange -> handle(exchange, "POST", user_service::login));
		server.createContext("/auth/logout", exchange -> handle(exchange, "POST", user_service::logout));
		server.createContext("/auth/validate", exchange -> handle(exchange, "GET", user_service::validate));
		server.setExecutor(Executors.newFixedThreadPool(8));
		server.start();
		System.out.println("User service running on http://localhost:" + PORT);
	}

	// Checks and sends login request
	private static void login(HttpExchange exchange) throws Exception {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		String username = jsonField(body, "username");
		String password = jsonField(body, "password");
		if (username == null || username.isBlank() || password == null || password.isEmpty()) {
			send(exchange, 400, error("username and password are required"));
			return;
		}

		try (Connection conn = connect()) {
			PreparedStatement find = conn.prepareStatement(
				"SELECT user_id, username, email, password_hash, user_role FROM users WHERE username = ?");
			find.setString(1, username.trim());
			ResultSet user = find.executeQuery();
			if (!user.next() || !passwordMatches(password, user.getString("password_hash"))) {
				send(exchange, 401, error("Invalid username or password"));
				return;
			}

			byte[] bytes = new byte[32];
			RANDOM.nextBytes(bytes);
			String token = HexFormat.of().formatHex(bytes);

			PreparedStatement insert = conn.prepareStatement("INSERT INTO sessions (token, user_id) VALUES (?, ?)");
			insert.setString(1, token);
			insert.setInt(2, user.getInt("user_id"));
			insert.executeUpdate();

			send(exchange, 200, "{\"token\": " + quote(token) + ", " + userFields(user) + "}");
		}
	}

	// Checks and sends logout request
	private static void logout(HttpExchange exchange) throws Exception {
		String token = bearerToken(exchange);
		if (token == null) {
			send(exchange, 401, error("Missing bearer token"));
			return;
		}
		try (Connection conn = connect()) {
			PreparedStatement delete = conn.prepareStatement("DELETE FROM sessions WHERE token = ?");
			delete.setString(1, token);
			if (delete.executeUpdate() == 0) {
				send(exchange, 401, error("Invalid or expired session"));
				return;
			}
		}
		send(exchange, 200, "{\"message\": \"Logged out\"}");
	}

	// Ensures that current user has access and is in right session
	private static void validate(HttpExchange exchange) throws Exception {
		String token = bearerToken(exchange);
		if (token == null) {
			send(exchange, 401, error("Missing bearer token"));
			return;
		}
		try (Connection conn = connect()) {
			PreparedStatement find = conn.prepareStatement(
				"SELECT u.user_id, u.username, u.email, u.user_role FROM sessions s JOIN users u ON u.user_id = s.user_id WHERE s.token = ?");
			find.setString(1, token);
			ResultSet user = find.executeQuery();
			if (!user.next()) {
				send(exchange, 401, error("Invalid or expired session"));
				return;
			}
			send(exchange, 200, "{" + userFields(user) + "}");
		}
	}

	private interface Action {
		void run(HttpExchange exchange) throws Exception;
	}

	private static void handle(HttpExchange exchange, String method, Action action) throws IOException {
		try {
			if (!method.equals(exchange.getRequestMethod())) {
				send(exchange, 405, error("Method not allowed"));
				return;
			}
			action.run(exchange);
		} catch (Exception e) {
			e.printStackTrace();
			send(exchange, 500, error("Internal server error"));
		} finally {
			exchange.close();
		}
	}

	private static Connection connect() throws SQLException {
		return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
	}

	// Checks for password matching using the hash function
	private static boolean passwordMatches(String password, String hash) {
		try {
			return BCrypt.checkpw(password, hash);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	// Return the current token
	private static String bearerToken(HttpExchange exchange) {
		String header = exchange.getRequestHeaders().getFirst("Authorization");
		if (header == null || !header.startsWith("Bearer ")) {
			return null;
		}
		String token = header.substring(7).trim();
		return token.isEmpty() ? null : token;
	}

	private static String jsonField(String json, String key) {
		Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(json);
		return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : null;
	}

	private static String quote(String value) {
		return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
	}

	private static String userFields(ResultSet user) throws SQLException {
		return "\"user_id\": " + user.getInt("user_id")
			+ ", \"username\": " + quote(user.getString("username"))
			+ ", \"email\": " + quote(user.getString("email"))
			+ ", \"role\": " + quote(user.getString("user_role"));
	}

	private static String error(String message) {
		return "{\"error\": " + quote(message) + "}";
	}

	private static void send(HttpExchange exchange, int status, String json) throws IOException {
		byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}
}
