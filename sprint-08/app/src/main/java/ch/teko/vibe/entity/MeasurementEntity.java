package ch.teko.vibe.entity;

import ch.teko.vibe.model.Measurement;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    /** Body height in cm. */
    private double height;

    /** Body mass in kg. */
    private double weight;

    protected MeasurementEntity() {
        // required by JPA
    }

    public MeasurementEntity(UserEntity user, LocalDate date, double height, double weight) {
        this.user = user;
        this.date = date;
        this.height = height;
        this.weight = weight;
    }

    public Measurement toModel() {
        return new Measurement(date, user.getLogin(), height, weight);
    }
}
