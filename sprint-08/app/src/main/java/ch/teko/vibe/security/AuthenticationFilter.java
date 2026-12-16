package ch.teko.vibe.security;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

/**
 * Protects all {@link Secured} resources (REQ 0052): the request must carry a valid token obtained
 * via {@code POST /users/login} in the header {@code Authorization: Bearer <token>}, otherwise it is
 * answered with 401 Unauthorized.
 */
@Secured
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {

    private static final String PREFIX = "Bearer ";

    @Inject
    SessionStore sessions;

    @Override
    public void filter(ContainerRequestContext request) {
        String header = request.getHeaderString(HttpHeaders.AUTHORIZATION);
        Optional<AuthenticatedUser> user = header != null && header.startsWith(PREFIX)
                ? sessions.find(header.substring(PREFIX.length()).strip())
                : Optional.empty();

        if (user.isEmpty()) {
            request.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer realm=\"vibe\"")
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("error", "Login required"))
                    .build());
            return;
        }

        boolean secure = request.getSecurityContext().isSecure();
        request.setSecurityContext(new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return user.get();
            }

            @Override
            public boolean isUserInRole(String role) {
                return false;
            }

            @Override
            public boolean isSecure() {
                return secure;
            }

            @Override
            public String getAuthenticationScheme() {
                return "Bearer";
            }
        });
    }
}
