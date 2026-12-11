package ch.teko.vibe.model;

import java.util.List;

/**
 * Response envelope for {@code GET /categories}: {@code {"categories": [...]}}.
 */
public record Categories(List<Category> categories) {
}
