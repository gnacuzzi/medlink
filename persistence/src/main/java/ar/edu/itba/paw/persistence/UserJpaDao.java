package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class UserJpaDao implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }

        return em.createQuery(
                        "FROM User u WHERE LOWER(u.email) = LOWER(:email)",
                        User.class)
                .setParameter("email", email.trim())
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findByIdNumber(String idNumber) {
        if (idNumber == null || idNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        return em.createQuery(
                        "FROM User u WHERE u.idNumber = :idNumber",
                        User.class)
                .setParameter("idNumber", idNumber.trim())
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public boolean isPatient(UUID id) {
        final Long count = em.createQuery(
                        "SELECT COUNT(p) FROM Patient p WHERE p.user.id = :userId", Long.class)
                .setParameter("userId", id)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public boolean isMedic(UUID id) {
        final Long count = em.createQuery(
                        "SELECT COUNT(m) FROM Medic m WHERE m.user.id = :userId", Long.class)
                .setParameter("userId", id)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public User create(User user) {
        final User newUser = new User(user.getIdNumber(), user.getFirstName(), user.getLastName(),
                user.getDateOfBirth(), user.getEmail(), user.getMobile(), user.getPasswordHash(), user.getLocale());
        em.persist(newUser);
        return newUser;
    }

    @Override
    public User update(User user) {
        return em.merge(user);
    }

    @Override
    public User delete(UUID id) {
        final User toDelete = em.find(User.class, id);
        if (toDelete == null) return null;
        em.remove(toDelete);
        return toDelete;
    }

    @Override
    public void updatePasswordHash(UUID userId, String newHash) {
        final User user = em.find(User.class, userId);
        if (user != null) {
            user.setUpdatedAt(LocalDateTime.now());
            user.setPasswordHash(newHash);
        }
    }

    @Override
    public boolean isEmailTaken(String email, UUID excludeUserId) {
        final Long count;

        if (excludeUserId == null) {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE LOWER(u.email) = LOWER(:email)",
                            Long.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } else {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE LOWER(u.email) = LOWER(:email) " +
                                    "AND u.id <> :excludeId",
                            Long.class)
                    .setParameter("email", email)
                    .setParameter("excludeId", excludeUserId)
                    .getSingleResult();
        }

        return count != null && count > 0;
    }

    @Override
    public boolean isMobileTaken(String mobile, UUID excludeUserId) {
        final Long count;

        if (excludeUserId == null) {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE u.mobile = :mobile",
                            Long.class)
                    .setParameter("mobile", mobile)
                    .getSingleResult();
        } else {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE u.mobile = :mobile " +
                                    "AND u.id <> :excludeId",
                            Long.class)
                    .setParameter("mobile", mobile)
                    .setParameter("excludeId", excludeUserId)
                    .getSingleResult();
        }

        return count != null && count > 0;
    }

    @Override
    public boolean isIdNumberTaken(String idNumber, UUID excludeUserId) {
        final Long count;

        if (excludeUserId == null) {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE u.idNumber = :idNumber",
                            Long.class)
                    .setParameter("idNumber", idNumber)
                    .getSingleResult();
        } else {
            count = em.createQuery(
                            "SELECT COUNT(u) " +
                                    "FROM User u " +
                                    "WHERE u.idNumber = :idNumber " +
                                    "AND u.id <> :excludeId",
                            Long.class)
                    .setParameter("idNumber", idNumber)
                    .setParameter("excludeId", excludeUserId)
                    .getSingleResult();
        }

        return count != null && count > 0;
    }
}
