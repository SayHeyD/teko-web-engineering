package ch.teko.vibe.resource;

import ch.teko.vibe.model.Measurement;
import ch.teko.vibe.model.NewMeasurement;
import ch.teko.vibe.repository.MeasurementRepository;
import ch.teko.vibe.security.AuthenticatedUser;
import ch.teko.vibe.security.Secured;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.util.List;

/**
 * {@code /rest/measurements}: BMI measurements of the logged-in user.
 */
@Secured
@Path("/measurements")
@Produces(MediaType.APPLICATION_JSON)
public class MeasurementResource {

    @Inject
    MeasurementRepository repository;

    @Context
    SecurityContext security;

    /**
     * @return 200 OK with all measurements of the logged-in user as a JSON array
     */
    @GET
    public List<Measurement> getAll() {
        return repository.findByUser(currentUser().id());
    }

    /**
     * Stores a new measurement for the logged-in user, e.g. {@code {"date": "11.12.2026", "height": 180.0, "weight": 80.0}}.
     *
     * @return 201 Created with the stored measurement, or 400 Bad Request if the data is incomplete or invalid
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(NewMeasurement measurement) {
        String error = validate(measurement);
        if (error != null) {
            return Errors.of(Response.Status.BAD_REQUEST, error);
        }
        Measurement stored = repository.save(currentUser().id(),
                measurement.date(), measurement.height(), measurement.weight());
        return Response.status(Response.Status.CREATED).entity(stored).build();
    }

    private AuthenticatedUser currentUser() {
        return (AuthenticatedUser) security.getUserPrincipal();
    }

    private static String validate(NewMeasurement m) {
        if (m == null) {
            return "Request body is missing";
        }
        if (m.date() == null) {
            return "date is required (format dd.MM.yyyy)";
        }
        if (!(m.height() > 0 && m.height() < 1000)) {
            return "height must be a positive number in cm";
        }
        if (!(m.weight() > 0 && m.weight() < 10000)) {
            return "weight must be a positive number in kg";
        }
        return null;
    }
}
