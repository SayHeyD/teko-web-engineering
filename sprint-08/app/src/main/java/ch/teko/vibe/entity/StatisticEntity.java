package ch.teko.vibe.entity;

import ch.teko.vibe.model.Statistic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Row of the table {@code statistic}: average BMI figures of a country.
 */
@Entity
@Table(name = "statistic")
public class StatisticEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String iso3166;

    @Column(name = "world_rank")
    private Integer rank;

    private Double total;

    private Double male;

    private Double female;

    public Statistic toModel() {
        return new Statistic(name, iso3166, rank, total, male, female);
    }
}
