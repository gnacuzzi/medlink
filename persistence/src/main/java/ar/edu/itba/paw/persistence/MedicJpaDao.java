package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Repository
public class MedicJpaDao implements MedicDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Medic findByUserId(UUID userId) {
        final List<Medic> medics = em.createQuery(
                "SELECT m FROM Medic m WHERE m.user.id = :userId", Medic.class)
                .setParameter("userId", userId)
                .getResultList();
        return medics.stream().findFirst().orElse(null);
    }

    @Override
    public Medic findById(UUID id) {
        return em.find(Medic.class, id);
    }

    @Override
    public Medic findByEmail(String email) {
        final List<Medic> medics = em.createQuery(
                "SELECT m FROM Medic m WHERE m.user.email = :email", Medic.class)
                .setParameter("email", email)
                .getResultList();
        return medics.stream().findFirst().orElse(null);
    }

    @Override
    public List<Medic> findAll(UUID userId, String specialty, String licenseNumber) {
        final StringBuilder jpql = new StringBuilder("SELECT m FROM Medic m WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            jpql.append(" AND m.user.id = :userId");
            params.put("userId", userId);
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            jpql.append(" AND LOWER(m.specialty) LIKE :specialty");
            params.put("specialty", containsParam(specialty));
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            jpql.append(" AND m.licenseNumber = :licenseNumber");
            params.put("licenseNumber", licenseNumber);
        }

        jpql.append(" ORDER BY m.createdAt DESC");

        final TypedQuery<Medic> query = em.createQuery(jpql.toString(), Medic.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    //todo: no se si se puede devolver eso o es una lista lo que hay que devolver
    @Override
    public PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber,
                                                   int page, int pageSize) {
        final StringBuilder where = new StringBuilder(" WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            where.append(" AND m.user.id = :userId");
            params.put("userId", userId);
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            where.append(" AND LOWER(m.specialty) LIKE :specialty ESCAPE '\\'");
            params.put("specialty", containsParam(specialty));
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            where.append(" AND m.licenseNumber = :licenseNumber");
            params.put("licenseNumber", licenseNumber.trim());
        }

        final TypedQuery<Long> countQuery = em.createQuery(
                "SELECT COUNT(m) FROM Medic m JOIN m.user u" + where, Long.class);
        params.forEach(countQuery::setParameter);
        final int totalItems = countQuery.getSingleResult().intValue();

        final int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        final int offset = (page - 1) * pageSize;

        final TypedQuery<Medic> dataQuery = em.createQuery(
                "SELECT m FROM Medic m JOIN m.user u" + where + " ORDER BY m.createdAt DESC", Medic.class);
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(offset);
        dataQuery.setMaxResults(pageSize);

        final List<Medic> medics = dataQuery.getResultList();
        return new PaginatedResult<>(medics, totalItems, pageSize, page, totalPages);
    }

    private static String containsParam(final String raw) {
        final String s = raw.trim().toLowerCase(java.util.Locale.ROOT);
        final String escaped = s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    @Override
    public Medic create(Medic medic) {
        em.persist(medic);
        return medic;
    }

    @Override
    public Medic update(Medic medic) {
        medic.setUpdatedAt(LocalDateTime.now());
        return em.merge(medic);
    }

    @Override
    public void delete(UUID id) {
        final Medic medic = em.find(Medic.class, id);
        if (medic != null) {
            em.remove(medic);
        }
    }

    @Override
    public Medic updateOfficeData(UUID medicId, String name, String address, String city, String postalCode, String country, LocalTime appointmentDuration) {
        final Medic medic = em.find(Medic.class, medicId);
        if (medic != null) {
            medic.setUpdatedAt(LocalDateTime.now());
            medic.setName(name);
            medic.setAddress(address);
            medic.setCity(city);
            medic.setPostalCode(postalCode);
            medic.setCountry(country);
            medic.setAppointmentDuration(appointmentDuration);
            return em.merge(medic);
        }
        return null;
    }

    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        //todo: hacer migracion de schedule
        /*
        return em.createQuery(
                "SELECT s FROM Schedule s WHERE s.medicId = :medicId ORDER BY s.weekday, s.startTime", Schedule.class)
                .setParameter("medicId", medicId)
                .getResultList();

         */
        return null;
    }

}
