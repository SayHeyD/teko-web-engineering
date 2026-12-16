package ch.teko.vibe.resource;

import ch.teko.vibe.entity.UserEntity;
import ch.teko.vibe.model.Credentials;
import ch.teko.vibe.model.LoginResult;
import ch.teko.vibe.model.PasswordChange;
import ch.teko.vibe.model.Registration;
import ch.teko.vibe.model.User;
import ch.teko.vibe.repository.UserRepository;
import ch.teko.vibe.security.AuthenticatedUser;
import ch.teko.vibe.security.PasswordHasher;
import ch.teko.vibe.security.Secured;
import ch.teko.vibe.security.SessionStore;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.net.URI;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * {@code /rest/users}: registration, login and password change.
 */
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private static final Pattern LOGIN_PATTERN = Pattern.compile("[a-z0-9._-]{3,50}");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final int MAX_NAME_LENGTH = 100;

    /** Used to hash something for unknown logins, so the response time does not reveal whether a login exists. */
    private static final byte[] DUMMY_SALT = PasswordHasher.newSalt();

    @Inject
    UserRepository users;

    @Inject
    SessionStore sessions;

    @Context
    SecurityContext security;

    /**
     * Registers a new user, e.g. {@code {"firstname": "Felix", "lastname": "Muster", "login": "felix", "password": "..."}}.
     *
     * @return 201 Created with the new user, 400 Bad Request for invalid data or 409 Conflict if the login is taken
     */
    @POST
    public Response register(Registration registration) {
        String error = validate(registration);
        if (error != null) {
            return Errors.of(Response.Status.BAD_REQUEST, error);
        }
        String login = normalizeLogin(registration.login());
        if (users.findByLogin(login).isPresent()) {
            return Errors.of(Response.Status.CONFLICT, "The login \"" + login + "\" is already taken");
        }

        byte[] salt = PasswordHasher.newSalt();
        UserEntity user = new UserEntity(registration.firstname().strip(), registration.lastname().strip(), login,
                PasswordHasher.hash(registration.password(), salt), salt);
        try {
            users.create(user);
        } catch (PersistenceException | jakarta.transaction.TransactionalException e) {
            // Unique constraint on login: registered concurrently by someone else
            return Errors.of(Response.Status.CONFLICT, "The login \"" + login + "\" is already taken");
        }
        return Response.created(URI.create("users/me")).entity(user.toModel()).build();
    }

    /**
     * Checks the login data, e.g. {@code {"login": "felix", "password": "..."}}.
     *
     * @return 200 OK with a bearer token and the user, or 401 Unauthorized for wrong login data
     */
    @POST
    @Path("/login")
    public Response login(Credentials credentials) {
        if (credentials == null || credentials.login() == null || credentials.password() == null) {
            return Errors.of(Response.Status.BAD_REQUEST, "login and password are required");
        }
        Optional<UserEntity> user = users.findByLogin(normalizeLogin(credentials.login()));
        boolean valid = user.isPresent()
                ? PasswordHasher.verify(credentials.password(), user.get().getSalt(), user.get().getPassword())
                : PasswordHasher.verify(credentials.password(), DUMMY_SALT, new byte[0]);
        if (!valid) {
            return Errors.of(Response.Status.UNAUTHORIZED, "Wrong login or password");
        }
        String token = sessions.create(user.get().getId(), user.get().getLogin());
        return Response.ok(new LoginResult(token, user.get().toModel())).build();
    }

    /**
     * Ends the session of the current token.
     *
     * @return 204 No Content
     */
    @POST
    @Path("/logout")
    @Secured
    public Response logout() {
        sessions.remove(currentUser().token());
        return Response.noContent().build();
    }

    /**
     * @return 200 OK with the logged-in user
     */
    @GET
    @Path("/me")
    @Secured
    public Response me() {
        return users.findById(currentUser().id())
                .map(user -> Response.ok(user.toModel()).build())
                .orElseGet(() -> Errors.of(Response.Status.NOT_FOUND, "User not found"));
    }

    /**
     * Changes the password of the logged-in user, e.g. {@code {"currentPassword": "...", "newPassword": "..."}}.
     * A new salt is generated (REQ 0054) and all other sessions of the user are logged out.
     *
     * @return 204 No Content, 400 Bad Request for an invalid new password or 403 Forbidden for a wrong current password
     */
    @PUT
    @Path("/me/password")
    @Secured
    public Response changePassword(PasswordChange change) {
        if (change == null || change.currentPassword() == null) {
            return Errors.of(Response.Status.BAD_REQUEST, "currentPassword and newPassword are required");
        }
        String error = validatePassword(change.newPassword());
        if (error != null) {
            return Errors.of(Response.Status.BAD_REQUEST, error);
        }
        AuthenticatedUser current = currentUser();
        UserEntity user = users.findById(current.id()).orElse(null);
        if (user == null) {
            return Errors.of(Response.Status.NOT_FOUND, "User not found");
        }
        if (!PasswordHasher.verify(change.currentPassword(), user.getSalt(), user.getPassword())) {
            return Errors.of(Response.Status.FORBIDDEN, "The current password is wrong");
        }

        byte[] salt = PasswordHasher.newSalt();
        users.updatePassword(user.getId(), PasswordHasher.hash(change.newPassword(), salt), salt);
        sessions.removeOthers(user.getId(), current.token());
        return Response.noContent().build();
    }

    private AuthenticatedUser currentUser() {
        return (AuthenticatedUser) security.getUserPrincipal();
    }

    /**
     * Logins are case-insensitive and stored in lower case.
     */
    private static String normalizeLogin(String login) {
        return login.strip().toLowerCase(Locale.ROOT);
    }

    private static String validate(Registration r) {
        if (r == null) {
            return "Request body is missing";
        }
        if (isBlank(r.firstname()) || r.firstname().strip().length() > MAX_NAME_LENGTH) {
            return "firstname is required (max. " + MAX_NAME_LENGTH + " characters)";
        }
        if (isBlank(r.lastname()) || r.lastname().strip().length() > MAX_NAME_LENGTH) {
            return "lastname is required (max. " + MAX_NAME_LENGTH + " characters)";
        }
        if (r.login() == null || !LOGIN_PATTERN.matcher(normalizeLogin(r.login())).matches()) {
            return "login must consist of 3 to 50 letters, digits, '.', '_' or '-'";
        }
        return validatePassword(r.password());
    }

    private static String validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            return "password must be between " + MIN_PASSWORD_LENGTH + " and " + MAX_PASSWORD_LENGTH + " characters long";
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
