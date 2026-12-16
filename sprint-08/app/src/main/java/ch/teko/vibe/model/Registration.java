package ch.teko.vibe.model;

/**
 * Request body of {@code POST /users}:
 * {@code {"firstname": "Felix", "lastname": "Muster", "login": "felix", "password": "..."}}.
 */
public record Registration(String firstname, String lastname, String login, String password) {
}
