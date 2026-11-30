package ch.teko.vibe.repository;

import ch.teko.vibe.model.Measurement;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides stored measurements. Contains static test data until a database is connected.
 */
@ApplicationScoped
public class MeasurementRepository {

    private static final List<Measurement> TEST_DATA = List.of(
            new Measurement(LocalDate.of(2025, 12, 1), "felix", 180.0, 80.0),
            new Measurement(LocalDate.of(2025, 12, 1), "beate", 150.0, 50.0),
            new Measurement(LocalDate.of(2025, 12, 8), "felix", 180.0, 78.5),
            new Measurement(LocalDate.of(2025, 12, 8), "beate", 150.0, 51.2),
            new Measurement(LocalDate.of(2025, 12, 15), "chris", 172.5, 95.3),
            new Measurement(LocalDate.of(2025, 12, 22), "felix", 180.0, 77.0),
            new Measurement(LocalDate.of(2025, 12, 22), "dana", 165.0, 47.8)
    );

    public List<Measurement> findAll() {
        return TEST_DATA;
    }
}
