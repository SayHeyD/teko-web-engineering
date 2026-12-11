package ch.teko.vibe.entity;

import ch.teko.vibe.model.Measurement;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Row of the table {@code measurement}: a measurement stored on request of a user (REQ 0021).
 */
@Entity
@Table(name = "measurement")
public class MeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate date;

    private String login;

    /** Body height in cm. */
    private double height;

    /** Body mass in kg. */
    private double weight;

    protected MeasurementEntity() {
        // required by JPA
    }

    public static MeasurementEntity of(Measurement measurement) {
        MeasurementEntity entity = new MeasurementEntity();
        entity.date = measurement.date();
        entity.login = measurement.user();
        entity.height = measurement.height();
        entity.weight = measurement.weight();
        return entity;
    }

    public Measurement toModel() {
        return new Measurement(date, login, height, weight);
    }
}
