package ch.teko.vibe.model;

import jakarta.json.bind.annotation.JsonbDateFormat;

import java.time.LocalDate;

/**
 * A single stored BMI measurement, serialized in the format agreed on in the team:
 * {@code {"date": "01.12.2025", "user": "felix", "height": 180.0, "weight": 80.0}}.
 *
 * @param date   date of the measurement
 * @param user   login of the user
 * @param height body height in cm
 * @param weight body mass in kg
 */
public record Measurement(
        @JsonbDateFormat("dd.MM.yyyy") LocalDate date,
        String user,
        double height,
        double weight) {
}
