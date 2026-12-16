package ch.teko.vibe.model;

/**
 * Request body of {@code PUT /users/me/password}: {@code {"currentPassword": "...", "newPassword": "..."}}.
 */
public record PasswordChange(String currentPassword, String newPassword) {
}
