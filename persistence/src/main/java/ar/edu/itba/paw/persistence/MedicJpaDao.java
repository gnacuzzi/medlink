package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.ResourceRevision;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.utils.SqlLikeUtils;
import ar.edu.itba.paw.persistence.utils.RowLocks;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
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
    public Optional<Medic> findByIdForUpdate(final UUID id) {
        return RowLocks.findByIdForUpdate(em, Medic.class, id);
    }

    @Override
    public void refreshAfterUpdate(final Medic medic) {
        // Use the revision assigned by the database trigger.
        em.flush();
        em.refresh(medic);
    }

    @Override
    public Optional<Medic> findById(UUID id) {
        return Optional.ofNullable(em.find(Medic.class, id));
    }

    @Override
    public Optional<Medic> findDetailById(final UUID id) {
        return em.createQuery("""
                SELECT DISTINCT m FROM Medic m
                JOIN FETCH m.user
                LEFT JOIN FETCH m.acceptedCoverageNames
                WHERE m.id = :id
                """, Medic.class)
                .setParameter("id", id)
                .getResultList().stream().findFirst();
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
    public Optional<Medic> findByLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        return em.createQuery(
                        "SELECT m FROM Medic m WHERE m.licenseNumber = :licenseNumber",
                        Medic.class)
                .setParameter("licenseNumber", licenseNumber.trim())
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public PaginatedResult<Medic> findAll(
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
            where.append(" AND LOWER(m.specialty) LIKE LOWER(:specialty) ESCAPE '\\'");
            params.put("specialty", SqlLikeUtils.escapeLikePattern(specialty));
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            where.append(" AND LOWER(m.license_number) LIKE LOWER(:license) ESCAPE '\\'");
            params.put("license", SqlLikeUtils.escapeLikePattern(licenseNumber));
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
        if (safePage > totalPages) return new PaginatedResult<>(List.of(), totalItems, safeSize, safePage, totalPages);

        String idSql =
                "SELECT CAST(m.id AS VARCHAR(36)) AS id " +
                        "FROM medics m INNER JOIN users u ON m.user_id = u.id" +
                        where +
                        " ORDER BY m.created_at DESC, m.id DESC";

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
                        "JOIN FETCH m.user " +
                        "WHERE m.id IN :ids",
                Medic.class
        );
        dataQ.setParameter("ids", ids);
        List<Medic> fetched = dataQ.getResultList();

        Map<UUID, Medic> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Medic::getId, m -> m));
        List<Medic> medics = new java.util.ArrayList<>(ids.size());
        for (UUID id : ids) {
            Medic medic = byId.get(id);
            if (medic != null) {
                medics.add(medic);
            }
        }

        return new PaginatedResult<>(medics, totalItems, safeSize, safePage, totalPages);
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
    public Medic updateOfficeData(UUID medicId, String name, String address, String city, String postalCode, String country, LocalTime appointmentDuration) {
        final Medic medic = em.find(Medic.class, medicId);
        if (medic != null) {
            medic.setUpdatedAt(ResourceRevision.next(medic.getUpdatedAt()));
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
    public Medic updateConsultationDetails(UUID medicId, BigDecimal appointmentPrice, Set<String> acceptedCoverageNames) {
        final Medic medic = em.find(Medic.class, medicId);
        if (medic == null) {
            return null;
        }
        if (appointmentPrice != null) {
            medic.setAppointmentPrice(appointmentPrice);
        }
        if (acceptedCoverageNames != null) {
            medic.replaceAcceptedCoverageNames(acceptedCoverageNames);
        }
        medic.setUpdatedAt(ResourceRevision.next(medic.getUpdatedAt()));
        return medic;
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

    @Override
    public Optional<MedicStats> getStats(final UUID medicId) {
        if (medicId == null) {
            return Optional.empty();
        }
        final Query query = em.createNativeQuery(
                "SELECT " +
                        "(SELECT COUNT(DISTINCT a.patient_id) FROM appointments a WHERE a.medic_id = m.id) AS unique_patients_count, " +
                        "(SELECT COUNT(*) FROM appointments a WHERE a.medic_id = m.id AND a.appointment_at > CURRENT_TIMESTAMP) AS upcoming_appointments_count, " +
                        "(SELECT COUNT(*) FROM exams e WHERE e.medic_id = m.id AND e.result_response IS NULL) AS pending_exams_count, " +
                        "(SELECT COUNT(*) FROM request_prescriptions r WHERE r.medic_id = m.id AND r.status = 'PENDING') AS pending_requests_count " +
                        "FROM medics m WHERE m.id = :medicId");
        query.setParameter("medicId", medicId);
        @SuppressWarnings("unchecked")
        final List<Object[]> rows = query.getResultList();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        final Object[] row = rows.get(0);
        return Optional.of(new MedicStats(
                ((Number) row[0]).longValue(), ((Number) row[1]).longValue(),
                ((Number) row[2]).longValue(), ((Number) row[3]).longValue()
        ));
    }

}
