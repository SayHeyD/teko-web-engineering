package ch.teko.vibe.model;

/**
 * A specific BMI range within a category.
 *
 * @param specific optional qualifier (e.g. "severely"), may be null
 * @param minimal  inclusive lower bound, null if unbounded
 * @param maximal  upper bound as display text (e.g. "&lt; 16.0"), null if unbounded
 */
public record CategoryItem(String specific, Double minimal, String maximal) {
}
