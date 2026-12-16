package ch.teko.vibe.security;

import java.security.Principal;

/**
 * The user a request was authenticated for, available via {@code SecurityContext#getUserPrincipal()}.
 *
 * @param token the bearer token of the request
 */
public record AuthenticatedUser(int id, String login, String token) implements Principal {

    @Override
    public String getName() {
        return login;
    }
}
