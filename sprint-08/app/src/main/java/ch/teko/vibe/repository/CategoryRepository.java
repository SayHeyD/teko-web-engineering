package ch.teko.vibe.repository;

import ch.teko.vibe.entity.CategoryEntity;
import ch.teko.vibe.model.Category;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Provides the BMI categories from the tables {@code category} and {@code category_range}.
 */
@ApplicationScoped
public class CategoryRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    /**
     * Runs in a transaction so that the ranges of each category can be loaded while mapping.
     */
    @Transactional
    public List<Category> findAll() {
        return em.createQuery("SELECT c FROM CategoryEntity c ORDER BY c.sortOrder", CategoryEntity.class)
                .getResultStream()
                .map(CategoryEntity::toModel)
                .toList();
    }
}
