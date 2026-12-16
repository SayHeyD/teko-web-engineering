package ch.teko.vibe.model;

/**
 * Response of a successful {@code POST /users/login}.
 *
 * @param token bearer token to send as {@code Authorization: Bearer <token>} with every further request
 * @param user  the logged-in user
 */
public record LoginResult(String token, User user) {
}
