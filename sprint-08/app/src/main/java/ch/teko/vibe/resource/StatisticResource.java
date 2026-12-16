package ch.teko.vibe.resource;

import ch.teko.vibe.model.Statistics;
import ch.teko.vibe.repository.StatisticRepository;
import ch.teko.vibe.security.Secured;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * {@code /rest/statistics}: BMI statistics per country.
 */
@Secured
@Path("/statistics")
@Produces(MediaType.APPLICATION_JSON)
public class StatisticResource {

    @Inject
    StatisticRepository repository;

    /**
     * @return 200 OK with all BMI statistics
     */
    @GET
    public Statistics getAll() {
        return new Statistics(repository.findAll());
    }
}
