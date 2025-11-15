package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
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
    public Optional<Medic> findByUserId(UUID userId) {
        final List<Medic> medics = em.createQuery(
                "SELECT m FROM Medic m WHERE m.user.id = :userId", Medic.class)
                .setParameter("userId", userId)
                .getResultList();
        return medics.stream().findFirst();
    }

    @Override
    public Optional<Medic> findById(UUID id) {
        return Optional.ofNullable(em.find(Medic.class, id));
    }

    @Override
    public Optional<Medic> findByEmail(String email) {
        final List<Medic> medics = em.createQuery(
                "SELECT m FROM Medic m WHERE m.user.email = :email", Medic.class)
                .setParameter("email", email)
                .getResultList();
        return medics.stream().findFirst();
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

    @Override
    public PaginatedResult<Medic> findAllPaginated(
            UUID userId,
            String specialty,
            String licenseNumber,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset   = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            where.append(" AND m.user_id = :userId");
            params.put("userId", userId);
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            where.append(" AND LOWER(m.specialty) LIKE LOWER(:specialty)");
            params.put("specialty", "%" + specialty.trim() + "%");
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            where.append(" AND m.license_number LIKE :license");
            params.put("license", "%" + licenseNumber.trim() + "%");
        }

        String countSql =
                "SELECT COUNT(*) " +
                        "FROM medics m INNER JOIN users u ON m.user_id = u.id" +
                        where;

        Query countQ = em.createNativeQuery(countSql);
        params.forEach(countQ::setParameter);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, safeSize, safePage, 0);

        int totalPages = (int) Math.ceil((double) totalItems / safeSize);

        String idSql =
                "SELECT CAST(m.id AS VARCHAR(36)) AS id " +
                        "FROM medics m INNER JOIN users u ON m.user_id = u.id" +
                        where +
                        " ORDER BY m.created_at DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(safeSize);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQ.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();

        if (ids.isEmpty()) return new PaginatedResult<>(List.of(), totalItems, safeSize, safePage, totalPages);

        TypedQuery<Medic> dataQ = em.createQuery(
                "SELECT m FROM Medic m " +
                        "WHERE m.id IN :ids " +
                        "ORDER BY m.createdAt DESC",
                Medic.class
        );
        dataQ.setParameter("ids", ids);
        List<Medic> medics = dataQ.getResultList();

        return new PaginatedResult<>(medics, totalItems, safeSize, safePage, totalPages);
    }


    private static String containsParam(final String raw) {
        final String s = raw.trim().toLowerCase(java.util.Locale.ROOT);
        final String escaped = s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    @Override
    public Medic create(UUID userId, String licenseNumber, String specialty) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        User user = em.getReference(User.class, userId);
        Medic medic = new Medic(user, licenseNumber, specialty);
        em.persist(medic);
        return medic;
    }

    @Override
    public Medic update(UUID id, String licenseNumber, String specialty, String address, String city, String postalCode, String country) {
        if (id == null) {
            throw new IllegalArgumentException("Medic ID cannot be null");
        }
        Medic medic = em.find(Medic.class, id);
        if (medic == null) {
            throw new IllegalArgumentException("Medic not found with ID: " + id);
        }
        if (licenseNumber != null) {
            medic.setLicenseNumber(licenseNumber);
        }
        if (specialty != null) {
            medic.setSpecialty(specialty);
        }
        if (address != null) {
            medic.setAddress(address);
        }
        if (city != null) {
            medic.setCity(city);
        }
        if (postalCode != null) {
            medic.setPostalCode(postalCode);
        }
        if (country != null) {
            medic.setCountry(country);
        }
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
