package ch.teko.vibe.entity;

import ch.teko.vibe.model.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Row of the table {@code category}: a general BMI category, e.g. "Underweight".
 */
@Entity
@Table(name = "category")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "sort_order")
    private int sortOrder;

    /** The specific ranges of this category (table {@code category_range}). */
    @OneToMany(mappedBy = "category")
    @OrderBy("sortOrder")
    private List<CategoryRangeEntity> ranges;

    public Category toModel() {
        return new Category(name, ranges.stream().map(CategoryRangeEntity::toItem).toList());
    }
}
