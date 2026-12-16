package ch.teko.vibe.entity;

import ch.teko.vibe.model.CategoryItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Row of the table {@code category_range}: one specific BMI range of a general category.
 */
@Entity
@Table(name = "category_range")
public class CategoryRangeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    /** Optional qualifier, e.g. "severely". */
    private String subcategory;

    /** Inclusive lower bound, null if unbounded. */
    private Double minimal;

    /** Exclusive upper bound, null if unbounded. */
    private Double maximal;

    @Column(name = "sort_order")
    private int sortOrder;

    /**
     * Maps the row to the API representation, where the upper bound is delivered as display text (e.g. "&lt; 16.0").
     */
    public CategoryItem toItem() {
        return new CategoryItem(subcategory, minimal, maximal == null ? null : "< " + maximal);
    }
}
