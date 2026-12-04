package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.model.PasswordResetToken;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PasswordResetTokenJpaDao implements PasswordResetTokenDao {

    @PersistenceContext
    private EntityManager em;


    @Override
    public void create(UUID userId, String token, LocalDateTime expiresAt) {
        if (userId == null || token == null || expiresAt == null) {
            throw new IllegalArgumentException("UserId, token, and expiresAt cannot be null");
        }
        
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUserId(userId);
        resetToken.setCreatedAt(LocalDateTime.now());
        resetToken.setExpiresAt(expiresAt);
        
        em.persist(resetToken);
    }

    @Override
    public Optional<PasswordResetToken> findValidByToken(String token, LocalDateTime now) {
        if (token == null || now == null) {
            return Optional.empty();
        }
        
        TypedQuery<PasswordResetToken> query = em.createQuery(
            "SELECT p FROM PasswordResetToken p WHERE p.token = :token AND p.expiresAt > :now AND p.usedAt IS NULL", 
            PasswordResetToken.class);
        query.setParameter("token", token);
        query.setParameter("now", now);
        
        List<PasswordResetToken> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public boolean markUsedIfValid(String token, LocalDateTime usedAt) {
        if (token == null || usedAt == null) {
            return false;
        }

        return em.createQuery("""
                UPDATE PasswordResetToken p SET p.usedAt = :usedAt
                WHERE p.token = :token AND p.usedAt IS NULL AND p.expiresAt > :usedAt
                """)
                .setParameter("usedAt", usedAt)
                .setParameter("token", token)
                .executeUpdate() == 1;
    }

    @Override
    public void invalidateUnused(final UUID userId, final LocalDateTime usedAt) {
        em.createQuery("""
                UPDATE PasswordResetToken p SET p.usedAt = :usedAt
                WHERE p.userId = :userId AND p.usedAt IS NULL AND p.expiresAt > :usedAt
                """)
                .setParameter("userId", userId)
                .setParameter("usedAt", usedAt)
                .executeUpdate();
    }

    @Override
    public void deleteExpired(LocalDateTime now) {
        if (now == null) {
            return;
        }
        
        em.createQuery("DELETE FROM PasswordResetToken p WHERE p.expiresAt <= :now OR p.usedAt IS NOT NULL")
          .setParameter("now", now)
          .executeUpdate();
    }

}
