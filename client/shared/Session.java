package shared;

import java.util.Map;

public class Session {

	private static Map<String, Object> user;

	public static void start(Map<String, Object> loggedInUser) {
		user = loggedInUser;
	}

	public static void end() {
		user = null;
	}

	public static int userId() {
		return Api.integer(user, "user_id");
	}

	public static String username() {
		return Api.str(user, "username");
	}

	public static String email() {
		return Api.str(user, "email");
	}

	public static String role() {
		return Api.str(user, "role");
	}
}
