package ch.teko.vibe.repository;

import ch.teko.vibe.model.Statistic;
import ch.teko.vibe.model.Statistics;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Provides the BMI statistics per country. Backed by a bundled JSON file until a database is connected.
 */
@ApplicationScoped
public class StatisticRepository {

    private List<Statistic> statistics;

    @PostConstruct
    void load() {
        statistics = List.copyOf(JsonResource.read("/data/statistics.json", Statistics.class).statistics());
    }

    public List<Statistic> findAll() {
        return statistics;
    }
}
