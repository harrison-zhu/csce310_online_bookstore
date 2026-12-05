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
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.HexFormat;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class user_service {

	private static final String DB_URL = "jdbc:mysql://localhost:3306/users_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "";
	private static final int PORT = 8001;

	private static final SecureRandom RANDOM = new SecureRandom();

	public static void main(String[] args) throws IOException {
		HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
		server.createContext("/auth/register", exchange -> handle(exchange, "POST", user_service::register));
		server.createContext("/auth/login", exchange -> handle(exchange, "POST", user_service::login));
		server.createContext("/auth/logout", exchange -> handle(exchange, "POST", user_service::logout));
		server.createContext("/auth/validate", exchange -> handle(exchange, "GET", user_service::validate));
		server.setExecutor(Executors.newFixedThreadPool(8));
		server.start();
		System.out.println("User service running on http://localhost:" + PORT);
	}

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

			String token = createSession(conn, user.getInt("user_id"));
			send(exchange, 200, "{\"token\": " + quote(token) + ", " + userFields(user) + "}");
		}
	}

	private static void register(HttpExchange exchange) throws Exception {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		String username = jsonField(body, "username");
		String email = jsonField(body, "email");
		String password = jsonField(body, "password");
		if (username == null || username.isBlank() || email == null || email.isBlank() || password == null || password.isEmpty()) {
			send(exchange, 400, error("username, email and password are required"));
			return;
		}
		username = username.trim();
		email = email.trim();
		if (!username.matches("[A-Za-z0-9_]{3,50}")) {
			send(exchange, 400, error("Username must be 3 to 50 letters, numbers or underscores"));
			return;
		}
		if (email.length() > 100 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			send(exchange, 400, error("Enter a valid email address"));
			return;
		}
		if (password.length() < 6) {
			send(exchange, 400, error("Password must be at least 6 characters"));
			return;
		}

		try (Connection conn = connect()) {
			PreparedStatement check = conn.prepareStatement("SELECT username FROM users WHERE username = ? OR email = ?");
			check.setString(1, username);
			check.setString(2, email);
			ResultSet existing = check.executeQuery();
			if (existing.next()) {
				String message = existing.getString("username").equalsIgnoreCase(username)
					? "That username is already taken"
					: "An account with that email already exists";
				send(exchange, 409, error(message));
				return;
			}

			PreparedStatement insert = conn.prepareStatement(
				"INSERT INTO users (username, email, password_hash, user_role) VALUES (?, ?, ?, 'customer')",
				Statement.RETURN_GENERATED_KEYS);
			insert.setString(1, username);
			insert.setString(2, email);
			insert.setString(3, BCrypt.hashpw(password, BCrypt.gensalt()));
			try {
				insert.executeUpdate();
			} catch (SQLIntegrityConstraintViolationException e) {
				send(exchange, 409, error("That username or email is already in use"));
				return;
			}
			ResultSet keys = insert.getGeneratedKeys();
			keys.next();
			int userId = keys.getInt(1);

			String token = createSession(conn, userId);
			send(exchange, 201, "{\"token\": " + quote(token)
				+ ", \"user_id\": " + userId
				+ ", \"username\": " + quote(username)
				+ ", \"email\": " + quote(email)
				+ ", \"role\": \"customer\"}");
		}
	}

	private static String createSession(Connection conn, int userId) throws SQLException {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		String token = HexFormat.of().formatHex(bytes);
		PreparedStatement insert = conn.prepareStatement("INSERT INTO sessions (token, user_id) VALUES (?, ?)");
		insert.setString(1, token);
		insert.setInt(2, userId);
		insert.executeUpdate();
		return token;
	}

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

	private static boolean passwordMatches(String password, String hash) {
		try {
			return BCrypt.checkpw(password, hash);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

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
