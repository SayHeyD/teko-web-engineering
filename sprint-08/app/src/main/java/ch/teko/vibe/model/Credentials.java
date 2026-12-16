package ch.teko.vibe.model;

/**
 * Request body of {@code POST /users/login}: {@code {"login": "felix", "password": "..."}}.
 */
public record Credentials(String login, String password) {
}
