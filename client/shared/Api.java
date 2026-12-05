package shared;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Api {

	public static final String USER_URL = "http://localhost:8001";
	public static final String BOOK_URL = "http://localhost:8002";
	public static final String ORDER_URL = "http://localhost:8003";

	private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
	private static String token;

	public static class ApiException extends Exception {
		public ApiException(String message) {
			super(message);
		}
	}

	public static Map<String, Object> login(String username, String password) throws ApiException {
		String body = "{\"username\": " + quote(username) + ", \"password\": " + quote(password) + "}";
		Map<String, Object> user = asMap(Json.parse(send("POST", USER_URL + "/auth/login", body)));
		token = str(user, "token");
		return user;
	}

	public static Map<String, Object> register(String username, String email, String password) throws ApiException {
		String body = "{\"username\": " + quote(username) + ", \"email\": " + quote(email) + ", \"password\": " + quote(password) + "}";
		Map<String, Object> user = asMap(Json.parse(send("POST", USER_URL + "/auth/register", body)));
		token = str(user, "token");
		return user;
	}

	public static void logout() {
		if (token != null) {
			try {
				send("POST", USER_URL + "/auth/logout", null);
			} catch (ApiException ignored) {
			}
		}
		token = null;
	}

	public static Object get(String url) throws ApiException {
		return Json.parse(send("GET", url, null));
	}

	public static Object post(String url, String json) throws ApiException {
		return Json.parse(send("POST", url, json));
	}

	public static Object put(String url, String json) throws ApiException {
		return Json.parse(send("PUT", url, json));
	}

	public static String getText(String url) throws ApiException {
		return send("GET", url, null);
	}

	public static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	private static String send(String method, String url, String json) throws ApiException {
		HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15));
		if (token != null) {
			builder.header("Authorization", "Bearer " + token);
		}
		if (json != null) {
			builder.header("Content-Type", "application/json");
			builder.method(method, HttpRequest.BodyPublishers.ofString(json));
		} else {
			builder.method(method, HttpRequest.BodyPublishers.noBody());
		}

		HttpResponse<String> response;
		try {
			response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
		} catch (IOException e) {
			throw new ApiException("Cannot reach the server at " + URI.create(url).getAuthority() + ". Is the service running?");
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ApiException("Request was interrupted");
		}

		if (response.statusCode() >= 400) {
			String message = "Request failed (" + response.statusCode() + ")";
			try {
				String error = str(asMap(Json.parse(response.body())), "error");
				if (error != null) {
					message = error;
				}
			} catch (RuntimeException ignored) {
			}
			throw new ApiException(message);
		}
		return response.body();
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> asMap(Object value) {
		return value instanceof Map ? (Map<String, Object>) value : new LinkedHashMap<>();
	}

	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> asList(Object value) {
		return value instanceof List ? (List<Map<String, Object>>) value : new ArrayList<>();
	}

	public static String str(Map<String, Object> map, String key) {
		Object value = map.get(key);
		return value == null ? null : String.valueOf(value);
	}

	public static double num(Map<String, Object> map, String key) {
		Object value = map.get(key);
		return value instanceof Number n ? n.doubleValue() : 0;
	}

	public static int integer(Map<String, Object> map, String key) {
		return (int) num(map, key);
	}

	public static String quote(String value) {
		StringBuilder sb = new StringBuilder("\"");
		for (char c : value.toCharArray()) {
			switch (c) {
				case '"' -> sb.append("\\\"");
				case '\\' -> sb.append("\\\\");
				case '\n' -> sb.append("\\n");
				case '\r' -> sb.append("\\r");
				case '\t' -> sb.append("\\t");
				default -> {
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
				}
			}
		}
		return sb.append('"').toString();
	}

	private static class Json {
		private final String s;
		private int i;

		private Json(String s) {
			this.s = s;
		}

		static Object parse(String text) {
			Json p = new Json(text);
			p.skip();
			Object value = p.value();
			p.skip();
			if (p.i != p.s.length()) {
				throw new IllegalArgumentException("Unexpected data after JSON value");
			}
			return value;
		}

		private Object value() {
			skip();
			if (i >= s.length()) {
				throw new IllegalArgumentException("Unexpected end of JSON");
			}
			char c = s.charAt(i);
			if (c == '{') {
				return object();
			}
			if (c == '[') {
				return array();
			}
			if (c == '"') {
				return string();
			}
			if (s.startsWith("true", i)) {
				i += 4;
				return Boolean.TRUE;
			}
			if (s.startsWith("false", i)) {
				i += 5;
				return Boolean.FALSE;
			}
			if (s.startsWith("null", i)) {
				i += 4;
				return null;
			}
			return number();
		}

		private Map<String, Object> object() {
			Map<String, Object> map = new LinkedHashMap<>();
			i++;
			skip();
			if (s.charAt(i) == '}') {
				i++;
				return map;
			}
			while (true) {
				skip();
				String key = string();
				skip();
				expect(':');
				map.put(key, value());
				skip();
				if (s.charAt(i) == ',') {
					i++;
				} else {
					expect('}');
					return map;
				}
			}
		}

		private List<Object> array() {
			List<Object> list = new ArrayList<>();
			i++;
			skip();
			if (s.charAt(i) == ']') {
				i++;
				return list;
			}
			while (true) {
				list.add(value());
				skip();
				if (s.charAt(i) == ',') {
					i++;
				} else {
					expect(']');
					return list;
				}
			}
		}

		private String string() {
			expect('"');
			StringBuilder sb = new StringBuilder();
			while (s.charAt(i) != '"') {
				char c = s.charAt(i++);
				if (c != '\\') {
					sb.append(c);
					continue;
				}
				char e = s.charAt(i++);
				switch (e) {
					case 'n' -> sb.append('\n');
					case 't' -> sb.append('\t');
					case 'r' -> sb.append('\r');
					case 'b' -> sb.append('\b');
					case 'f' -> sb.append('\f');
					case 'u' -> {
						sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
						i += 4;
					}
					default -> sb.append(e);
				}
			}
			i++;
			return sb.toString();
		}

		private Number number() {
			int start = i;
			while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
				i++;
			}
			String n = s.substring(start, i);
			if (n.isEmpty()) {
				throw new IllegalArgumentException("Invalid JSON at position " + start);
			}
			if (n.contains(".") || n.contains("e") || n.contains("E")) {
				return Double.parseDouble(n);
			}
			return Long.parseLong(n);
		}

		private void expect(char c) {
			if (i >= s.length() || s.charAt(i) != c) {
				throw new IllegalArgumentException("Expected '" + c + "' at position " + i);
			}
			i++;
		}

		private void skip() {
			while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
				i++;
			}
		}
	}
}
