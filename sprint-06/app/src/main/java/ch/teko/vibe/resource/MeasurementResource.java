package ch.teko.vibe.resource;

import ch.teko.vibe.model.Measurement;
import ch.teko.vibe.repository.MeasurementRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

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
}
