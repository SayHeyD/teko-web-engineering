package ch.teko.vibe.model;

/**
 * A registered user as delivered by the API (password and salt are never exposed).
 */
public record User(Integer id, String firstname, String lastname, String login) {
}
