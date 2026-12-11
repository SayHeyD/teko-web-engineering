package ch.teko.vibe.repository;

import ch.teko.vibe.entity.MeasurementEntity;
import ch.teko.vibe.model.Measurement;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Reads and stores measurements in the table {@code measurement}.
 */
@ApplicationScoped
public class MeasurementRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    public List<Measurement> findAll() {
        return em.createQuery("SELECT m FROM MeasurementEntity m ORDER BY m.date, m.id", MeasurementEntity.class)
                .getResultStream()
                .map(MeasurementEntity::toModel)
                .toList();
    }

    @Transactional
    public Measurement save(Measurement measurement) {
        MeasurementEntity entity = MeasurementEntity.of(measurement);
        em.persist(entity);
        return entity.toModel();
    }
}
