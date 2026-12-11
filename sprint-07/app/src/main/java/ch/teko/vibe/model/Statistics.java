package ch.teko.vibe.model;

import java.util.List;

/**
 * Response envelope for {@code GET /statistics}: {@code {"statistics": [...]}}.
 */
public record Statistics(List<Statistic> statistics) {
}
