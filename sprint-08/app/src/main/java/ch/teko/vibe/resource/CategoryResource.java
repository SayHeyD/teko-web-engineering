package ch.teko.vibe.resource;

import ch.teko.vibe.model.Categories;
import ch.teko.vibe.repository.CategoryRepository;
import ch.teko.vibe.security.Secured;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * {@code /rest/categories}: BMI categories.
 */
@Secured
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    CategoryRepository repository;

    /**
     * @return 200 OK with all BMI categories
     */
    @GET
    public Categories getAll() {
        return new Categories(repository.findAll());
    }
}
