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
    public User findById(UUID id) {
        return em.find(User.class, id);
    }

    //todo: revisar si esto anda bien
    @Override
    public List<User> findAll(final String email, final String idNumber, final String mobile) {
        final StringBuilder jpql = new StringBuilder("SELECT u FROM User u WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (email != null && !email.isBlank()) {
            jpql.append(" AND LOWER(u.email) LIKE :email ESCAPE '\\'");
            params.put("email", containsParam(email));
        }
        if (idNumber != null && !idNumber.isBlank()) {
            jpql.append(" AND LOWER(u.idNumber) LIKE :idNumber ESCAPE '\\'");
            params.put("idNumber", containsParam(idNumber));
        }
        if (mobile != null && !mobile.isBlank()) {
            jpql.append(" AND LOWER(u.mobile) LIKE :mobile ESCAPE '\\'");
            params.put("mobile", containsParam(mobile));
        }

        jpql.append(" ORDER BY u.lastName ASC, u.firstName ASC");

        final TypedQuery<User> q = em.createQuery(jpql.toString(), User.class);
        params.forEach(q::setParameter);
        return q.getResultList();
    }

    private static String containsParam(final String raw) {
        final String s = raw.trim().toLowerCase(Locale.ROOT);
        final String escaped = s
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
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
        user.setUpdatedAt(LocalDateTime.now());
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
    public User findByEmail(String email) {
        final List<User> users = em.createQuery("FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultList();
        return users.stream().findAny().orElse(null);
    }

    @Override
    public boolean isEmailTaken(String email, UUID excludeUserId) {
        final Long count = em.createQuery(
                        "SELECT COUNT(u) " +
                                "FROM User u " +
                                "WHERE LOWER(u.email) = LOWER(:email) " +
                                "AND (:excludeId IS NULL OR u.id <> :excludeId)",
                        Long.class)
                .setParameter("email", email)
                .setParameter("excludeId", excludeUserId)
                .getSingleResult();

        return count != null && count > 0;
    }

    @Override
    public boolean isMobileTaken(String mobile, UUID excludeUserId) {
        final Long count = em.createQuery(
                        "SELECT COUNT(u) " +
                                "FROM User u " +
                                "WHERE u.mobile = :mobile " +
                                "AND (:excludeId IS NULL OR u.id <> :excludeId)",
                        Long.class)
                .setParameter("mobile", mobile)
                .setParameter("excludeId", excludeUserId)
                .getSingleResult();

        return count != null && count > 0;
    }
}
