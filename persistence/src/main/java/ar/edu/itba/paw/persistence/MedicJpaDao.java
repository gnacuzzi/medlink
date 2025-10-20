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
    public PaginatedResult<Medic> findAllPaginated(
            UUID userId,
            String specialty,
            String licenseNumber,
            int page,
            int pageSize
    ) {
        final int safePageSize = Math.max(1, pageSize);
        final int safePage = Math.max(1, page);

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

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(m) FROM Medic m JOIN m.user u" + where, Long.class);
        params.forEach(countQ::setParameter);
        final int totalItems = countQ.getSingleResult().intValue();
        final int totalPages = (int) Math.ceil((double) totalItems / safePageSize);

        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, safePageSize, safePage, 0);
        }
        if (safePage > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, safePageSize, safePage, totalPages);
        }

        final int offset = (safePage - 1) * safePageSize;

        final TypedQuery<Object[]> idQ = em.createQuery(
            "SELECT DISTINCT m.id, m.createdAt " +
                "FROM Medic m JOIN m.user u" + where +
                " ORDER BY m.createdAt DESC, m.id DESC",
            Object[].class);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(safePageSize);

        final List<Object[]> idRows = idQ.getResultList();
        final List<UUID> ids = new ArrayList<>(idRows.size());
        for (Object[] row : idRows) {
            ids.add((UUID) row[0]);
        }
        if (ids.isEmpty()) {
            return new PaginatedResult<>(List.of(), totalItems, safePageSize, safePage, totalPages);
        }

        final TypedQuery<Medic> dataQ = em.createQuery(
                "SELECT m FROM Medic m JOIN FETCH m.user WHERE m.id IN :ids",
                Medic.class);
        dataQ.setParameter("ids", ids);
        final List<Medic> unsorted = dataQ.getResultList();

        final Map<UUID, Medic> byId = unsorted.stream()
                .collect(java.util.stream.Collectors.toMap(Medic::getId, x -> x));
        final List<Medic> medics = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Medic m = byId.get(id);
            if (m != null) medics.add(m);
        }

        return new PaginatedResult<>(medics, totalItems, safePageSize, safePage, totalPages);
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
        if (medicId == null) {
            return List.of();
        }
        
        return em.createQuery(
                "SELECT s FROM Schedule s WHERE s.medicId = :medicId ORDER BY s.weekday, s.startTime", Schedule.class)
                .setParameter("medicId", medicId)
                .getResultList();
    }

}
