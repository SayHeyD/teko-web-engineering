package ch.teko.vibe.model;

import jakarta.json.bind.annotation.JsonbDateFormat;

import java.time.LocalDate;

/**
 * Request body of {@code POST /measurements}: {@code {"date": "01.12.2025", "height": 180.0, "weight": 80.0}}.
 * The user is taken from the login (bearer token), not from the body.
 */
public record NewMeasurement(
        @JsonbDateFormat("dd.MM.yyyy") LocalDate date,
        double height,
        double weight) {
}
