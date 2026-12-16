package ch.teko.vibe.filter;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.util.Set;

/**
 * Rejects every HTTP method except GET, POST and PUT with 405 Method Not Allowed.
 * <p>
 * JAX-RS already answers unmapped methods (PUT, DELETE, ...) with 405, but it handles
 * HEAD and OPTIONS automatically. This filter makes sure the service only answers GET,
 * POST and PUT requests (the latter two only where a resource supports them, e.g.
 * {@code POST /measurements} or {@code PUT /users/me/password}; elsewhere JAX-RS answers 405 itself).
 */
@Provider
@PreMatching
public class AllowedMethodsFilter implements ContainerRequestFilter {

    private static final Set<String> ALLOWED_METHODS = Set.of(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT);

    @Override
    public void filter(ContainerRequestContext request) {
        if (!ALLOWED_METHODS.contains(request.getMethod())) {
            request.abortWith(Response.status(Response.Status.METHOD_NOT_ALLOWED)
                    .header(HttpHeaders.ALLOW, String.join(", ", ALLOWED_METHODS))
                    .build());
        }
    }
}
