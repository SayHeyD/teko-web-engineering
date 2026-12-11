package ch.teko.vibe.entity;

import ch.teko.vibe.model.CategoryItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Row of the table {@code category}: one specific BMI range of a general category.
 */
@Entity
@Table(name = "category")
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Name of the general category, e.g. "Underweight". */
    private String name;

    /** Optional qualifier, e.g. "severely". */
    @Column(name = "subcategory")
    private String specific;

    /** Inclusive lower bound, null if unbounded. */
    private Double minimal;

    /** Exclusive upper bound, null if unbounded. */
    private Double maximal;

    @Column(name = "sort_order")
    private int sortOrder;

    public String getName() {
        return name;
    }

    /**
     * Maps the row to the API representation, where the upper bound is delivered as display text (e.g. "&lt; 16.0").
     */
    public CategoryItem toItem() {
        return new CategoryItem(specific, minimal, maximal == null ? null : "< " + maximal);
    }
}
