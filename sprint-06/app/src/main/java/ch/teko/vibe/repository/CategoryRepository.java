package ch.teko.vibe.repository;

import ch.teko.vibe.model.Category;
import ch.teko.vibe.model.Categories;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Provides the BMI categories. Backed by a bundled JSON file until a database is connected.
 */
@ApplicationScoped
public class CategoryRepository {

    private List<Category> categories;

    @PostConstruct
    void load() {
        categories = List.copyOf(JsonResource.read("/data/categories.json", Categories.class).categories());
    }

    public List<Category> findAll() {
        return categories;
    }
}
