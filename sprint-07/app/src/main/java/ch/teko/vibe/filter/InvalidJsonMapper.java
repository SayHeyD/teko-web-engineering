package ch.teko.vibe.filter;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Answers request bodies that cannot be deserialized (malformed JSON, wrong date format, ...)
 * with 400 Bad Request instead of the default 500 error page.
 */
@Provider
public class InvalidJsonMapper implements ExceptionMapper<ProcessingException> {

    @Override
    public Response toResponse(ProcessingException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", "Invalid JSON body (expected e.g. "
                        + "{\"date\": \"01.12.2025\", \"user\": \"felix\", \"height\": 180.0, \"weight\": 80.0})"))
                .build();
    }
}
