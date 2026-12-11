package ch.teko.vibe.repository;

import ch.teko.vibe.entity.CategoryEntity;
import ch.teko.vibe.model.Category;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides the BMI categories from the table {@code category}.
 * <p>
 * The table holds one row per specific range; rows with the same name are grouped into one
 * general category, keeping the order defined by {@code sort_order}.
 */
@ApplicationScoped
public class CategoryRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    public List<Category> findAll() {
        List<CategoryEntity> rows = em
                .createQuery("SELECT c FROM CategoryEntity c ORDER BY c.sortOrder", CategoryEntity.class)
                .getResultList();

        return rows.stream()
                .collect(Collectors.groupingBy(CategoryEntity::getName, LinkedHashMap::new,
                        Collectors.mapping(CategoryEntity::toItem, Collectors.toList())))
                .entrySet().stream()
                .map(e -> new Category(e.getKey(), e.getValue()))
                .toList();
    }
}
