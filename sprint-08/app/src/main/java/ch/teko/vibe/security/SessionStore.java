package ch.teko.vibe.security;

import jakarta.enterprise.context.ApplicationScoped;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the bearer tokens of logged-in users in memory.
 * <p>
 * A token is a random 256-bit value, valid for {@link #LIFETIME}. Restarting the service logs out every user.
 */
@ApplicationScoped
public class SessionStore {

    static final Duration LIFETIME = Duration.ofHours(8);

    private record Session(int userId, String login, Instant expiresAt) {
    }

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    /**
     * @return a new token for the given user
     */
    public String create(int userId, String login) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(userId, login, Instant.now().plus(LIFETIME)));
        return token;
    }

    public Optional<AuthenticatedUser> find(String token) {
        Session session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(new AuthenticatedUser(session.userId(), session.login(), token));
    }

    public void remove(String token) {
        sessions.remove(token);
    }

    /**
     * Logs out all other sessions of a user, e.g. after a password change.
     */
    public void removeOthers(int userId, String keepToken) {
        sessions.entrySet().removeIf(e -> e.getValue().userId() == userId && !e.getKey().equals(keepToken));
    }
}
