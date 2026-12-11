package ch.teko.vibe.resource;

import ch.teko.vibe.model.Measurement;
import ch.teko.vibe.repository.MeasurementRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

/**
 * {@code /rest/measurements}: stored BMI measurements.
 */
@Path("/measurements")
@Produces(MediaType.APPLICATION_JSON)
public class MeasurementResource {

    @Inject
    MeasurementRepository repository;

    /**
     * @return 200 OK with all stored measurements as a JSON array
     */
    @GET
    public List<Measurement> getAll() {
        return repository.findAll();
    }

    /**
     * Stores a new measurement, e.g. {@code {"date": "11.12.2026", "user": "felix", "height": 180.0, "weight": 80.0}}.
     *
     * @return 201 Created with the stored measurement, or 400 Bad Request if the data is incomplete or invalid
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(Measurement measurement) {
        String error = validate(measurement);
        if (error != null) {
            return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", error)).build();
        }
        Measurement stored = repository.save(new Measurement(
                measurement.date(), measurement.user().strip(), measurement.height(), measurement.weight()));
        return Response.status(Response.Status.CREATED).entity(stored).build();
    }

    private static String validate(Measurement m) {
        if (m == null) {
            return "Request body is missing";
        }
        if (m.date() == null) {
            return "date is required (format dd.MM.yyyy)";
        }
        if (m.user() == null || m.user().isBlank()) {
            return "user is required";
        }
        if (m.user().strip().length() > 50) {
            return "user must not exceed 50 characters";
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
