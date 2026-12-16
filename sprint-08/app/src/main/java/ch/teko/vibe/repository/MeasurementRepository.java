package ch.teko.vibe.repository;

import ch.teko.vibe.entity.MeasurementEntity;
import ch.teko.vibe.entity.UserEntity;
import ch.teko.vibe.model.Measurement;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Reads and stores measurements in the table {@code measurement}.
 */
@ApplicationScoped
public class MeasurementRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    public List<Measurement> findByUser(int userId) {
        return em.createQuery("SELECT m FROM MeasurementEntity m WHERE m.user.id = :userId ORDER BY m.date, m.id",
                        MeasurementEntity.class)
                .setParameter("userId", userId)
                .getResultStream()
                .map(MeasurementEntity::toModel)
                .toList();
    }

    @Transactional
    public Measurement save(int userId, LocalDate date, double height, double weight) {
        MeasurementEntity entity = new MeasurementEntity(em.find(UserEntity.class, userId), date, height, weight);
        em.persist(entity);
        return entity.toModel();
    }
}
