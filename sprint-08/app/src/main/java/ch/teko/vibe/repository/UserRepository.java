package ch.teko.vibe.repository;

import ch.teko.vibe.entity.UserEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.Optional;

/**
 * Creates, reads and updates users in the table {@code user}.
 */
@ApplicationScoped
public class UserRepository {

    @PersistenceContext(unitName = "vibe")
    EntityManager em;

    public Optional<UserEntity> findById(int id) {
        return Optional.ofNullable(em.find(UserEntity.class, id));
    }

    public Optional<UserEntity> findByLogin(String login) {
        return em.createQuery("SELECT u FROM UserEntity u WHERE u.login = :login", UserEntity.class)
                .setParameter("login", login)
                .getResultStream()
                .findFirst();
    }

    @Transactional
    public UserEntity create(UserEntity user) {
        em.persist(user);
        return user;
    }

    @Transactional
    public void updatePassword(int userId, byte[] passwordHash, byte[] salt) {
        em.find(UserEntity.class, userId).setPassword(passwordHash, salt);
    }
}
