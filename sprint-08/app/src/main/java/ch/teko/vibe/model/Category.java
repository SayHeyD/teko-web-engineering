package ch.teko.vibe.model;

import java.util.List;

/**
 * A general BMI category (e.g. "Underweight") with its specific sub-ranges.
 */
public record Category(String name, List<CategoryItem> items) {
}
