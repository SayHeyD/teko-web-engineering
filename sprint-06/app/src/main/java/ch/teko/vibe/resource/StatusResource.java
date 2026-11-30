package ch.teko.vibe.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * {@code /rest}: simple status response on the API base URL.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class StatusResource {

    public record Status(String service, String status) {
    }

    private static final Status STATUS = new Status("VIBE REST API", "ok");

    /**
     * @return 200 OK with the service status
     */
    @GET
    public Status getStatus() {
        return STATUS;
    }
}
