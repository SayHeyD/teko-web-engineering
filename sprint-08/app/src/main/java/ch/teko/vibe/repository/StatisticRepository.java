package ch.teko.vibe.repository;

import ch.teko.vibe.entity.StatisticEntity;
import ch.teko.vibe.model.Statistic;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

/**
 * Provides the BMI statistics per country from the table {@code statistic}.
 */
@ApplicationScoped
public class StatisticRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    public List<Statistic> findAll() {
        return em.createQuery("SELECT s FROM StatisticEntity s ORDER BY s.name", StatisticEntity.class)
                .getResultStream()
                .map(StatisticEntity::toModel)
                .toList();
    }
}
