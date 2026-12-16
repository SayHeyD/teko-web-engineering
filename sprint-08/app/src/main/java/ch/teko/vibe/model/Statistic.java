package ch.teko.vibe.model;

/**
 * Average BMI figures of a country. Numeric values are null when no data is available.
 */
public record Statistic(String name, String iso3166, Integer rank, Double total, Double male, Double female) {
}
