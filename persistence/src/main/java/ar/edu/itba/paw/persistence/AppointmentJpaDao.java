package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.persistence.utils.SqlErrors;
import ar.edu.itba.paw.persistence.utils.SqlLikeUtils;
import ar.edu.itba.paw.persistence.utils.RowLocks;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class AppointmentJpaDao implements AppointmentDao {

    private static final String FOREIGN_KEY_VIOLATION = "23503";

    private static final String APPOINTMENT_WITH_PARTICIPANTS = """
            SELECT a FROM Appointment a
            JOIN FETCH a.medic m
            JOIN FETCH m.user
            JOIN FETCH a.patient p
            JOIN FETCH p.user
            """;

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Appointment> findByIdForUpdate(final UUID id) {
        return RowLocks.findByIdForUpdate(em, Appointment.class, id);
    }

    @Override
    public Optional<Appointment> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Appointment.class, id));
    }

    @Override
    public Optional<Appointment> findDetailById(final UUID id) {
        return em.createQuery(APPOINTMENT_WITH_PARTICIPANTS + "WHERE a.id = :id", Appointment.class)
                .setParameter("id", id)
                .getResultList().stream().findFirst();
    }

    @Override
    public PaginatedResult<Appointment> findAll(
            UUID medicId,
            UUID patientId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean isDescending,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (medicId != null) {
            where.append(" AND a.medic_id = :medicId");
            params.put("medicId", medicId);
        }
        if (patientId != null) {
            where.append(" AND a.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (startDate != null) {
            where.append(" AND a.appointment_at >= :startDate");
            params.put("startDate", startDate);
        }
        if (endDate != null) {
            where.append(" AND a.appointment_at <= :endDate");
            params.put("endDate", endDate);
        }

        String countSql = "SELECT COUNT(*) FROM appointments a" + where;
        Query countQuery = em.createNativeQuery(countSql);
        applyParameters(countQuery, params);
        int totalItems = ((Number) countQuery.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, safeSize, safePage, 0);
        }
        int totalPages = (int) Math.ceil((double) totalItems / safeSize);
        if (safePage > totalPages) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        String orderDir = isDescending ? "DESC" : "ASC";
        String idSql = "SELECT CAST(a.id AS VARCHAR(36)) AS id FROM appointments a" + where +
                " ORDER BY a.appointment_at " + orderDir + ", a.id " + orderDir;

        Query idQuery = em.createNativeQuery(idSql);
        applyParameters(idQuery, params);
        idQuery.setMaxResults(safeSize);
        idQuery.setFirstResult(offset);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQuery.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();

        if (ids.isEmpty()) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        TypedQuery<Appointment> dataQuery = em.createQuery(
                APPOINTMENT_WITH_PARTICIPANTS + "WHERE a.id IN :ids", Appointment.class);
        dataQuery.setParameter("ids", ids);
        List<Appointment> fetched = dataQuery.getResultList();

        Map<UUID, Appointment> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Appointment::getId, a -> a));
        List<Appointment> appointments = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            Appointment appointment = byId.get(id);
            if (appointment != null) {
                appointments.add(appointment);
            }
        }

        return new PaginatedResult<>(appointments, totalItems, safeSize, safePage, totalPages);

    }

    @Override
    public List<Appointment> findInRange(
            UUID medicId,
            UUID patientId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            boolean isDescending
    ) {
        StringBuilder jpql = new StringBuilder("SELECT a FROM Appointment a WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (medicId != null) {
            jpql.append(" AND a.medic.id = :medicId");
            params.put("medicId", medicId);
        }
        if (patientId != null) {
            jpql.append(" AND a.patient.id = :patientId");
            params.put("patientId", patientId);
        }
        if (startDate != null) {
            jpql.append(" AND a.appointmentAt >= :startDate");
            params.put("startDate", startDate);
        }
        if (endDate != null) {
            jpql.append(" AND a.appointmentAt <= :endDate");
            params.put("endDate", endDate);
        }

        String orderDir = isDescending ? "DESC" : "ASC";
        jpql.append(" ORDER BY a.appointmentAt ").append(orderDir);

        TypedQuery<Appointment> query = em.createQuery(jpql.toString(), Appointment.class);
        params.forEach(query::setParameter);

        return query.getResultList();
    }

    private static void applyParameters(Query q, Map<String, Object> params) {
        for (Map.Entry<String, Object> e : params.entrySet()) {
            q.setParameter(e.getKey(), e.getValue());
        }
    }

    @Override
    public Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        if (medicId == null || patientId == null || appointmentAt == null || reason == null) {
            throw new IllegalArgumentException("All parameters are required for creating an appointment");
        }

        Medic medic = em.find(Medic.class, medicId);
        Patient patient = em.find(Patient.class, patientId);

        if (medic == null) {
            throw new IllegalArgumentException("Medic not found with ID: " + medicId);
        }
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }

        Appointment appointment = new Appointment(medic, patient, appointmentAt, reason);
        em.persist(appointment);
        return appointment;
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            return;
        }
        Appointment appointment = em.find(Appointment.class, id);
        if (appointment != null) {
            try {
                em.remove(appointment);
                em.flush();
            } catch (RuntimeException failure) {
                if (!SqlErrors.hasState(failure, FOREIGN_KEY_VIOLATION)) {
                    throw failure;
                }
                final ConflictException conflict = new ConflictException(Map.of("form", "appointmentHasLinkedRecords"),
                        "This appointment cannot be canceled because it has linked records.");
                conflict.initCause(failure);
                throw conflict;
            }
        }
    }

    @Override
    public boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId) {
        if (medicId == null || appointmentAt == null) {
            return false;
        }

        StringBuilder jpql = new StringBuilder(
                "SELECT COUNT(a) FROM Appointment a WHERE a.medic.id = :medicId AND a.appointmentAt = :appointmentAt");

        if (excludeAppointmentId != null) {
            jpql.append(" AND a.id != :excludeAppointmentId");
        }

        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        query.setParameter("medicId", medicId);
        query.setParameter("appointmentAt", appointmentAt);
        if (excludeAppointmentId != null) {
            query.setParameter("excludeAppointmentId", excludeAppointmentId);
        }

        return query.getSingleResult() > 0;
    }

    @Override
    public PaginatedResult<Medic> findMedicsByPatient(
            UUID patientId,
            String specialty,
            String licenseNumber,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE a.patient_id = :patientId");
        Map<String, Object> params = new HashMap<>();
        params.put("patientId", patientId);

        if (specialty != null && !specialty.trim().isEmpty()) {
            where.append(" AND LOWER(m.specialty) LIKE LOWER(:specialty) ESCAPE '\\'");
            params.put("specialty", SqlLikeUtils.escapeLikePattern(specialty));
        }

        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            where.append(" AND LOWER(m.license_number) LIKE LOWER(:licenseNumber) ESCAPE '\\\'");
            params.put("licenseNumber", SqlLikeUtils.escapeLikePattern(licenseNumber));
        }

        String countSql = "SELECT COUNT(DISTINCT m.id) " +
                "FROM appointments a " +
                "INNER JOIN medics m ON a.medic_id = m.id " +
                where;
        Query countQuery = em.createNativeQuery(countSql);
        applyParameters(countQuery, params);
        int totalItems = ((Number) countQuery.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, safeSize, safePage, 0);
        }

        int totalPages = (int) Math.ceil((double) totalItems / safeSize);
        if (safePage > totalPages) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        String idSql = "SELECT CAST(m.id AS VARCHAR(36)) AS id " +
                "FROM appointments a " +
                "INNER JOIN medics m ON a.medic_id = m.id " +
                "INNER JOIN users mu ON m.user_id = mu.id " +
                where +
                " GROUP BY m.id, mu.last_name, mu.first_name " +
                " ORDER BY mu.last_name ASC, mu.first_name ASC, m.id ASC";

        Query idQuery = em.createNativeQuery(idSql);
        applyParameters(idQuery, params);
        idQuery.setMaxResults(safeSize);
        idQuery.setFirstResult(offset);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQuery.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();

        if (ids.isEmpty()) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        TypedQuery<Medic> dataQuery = em.createQuery(
                "SELECT m FROM Medic m JOIN FETCH m.user WHERE m.id IN :ids",
                Medic.class
        );
        dataQuery.setParameter("ids", ids);

        List<Medic> fetched = dataQuery.getResultList();
        Map<UUID, Medic> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Medic::getId, m -> m));
        List<Medic> medics = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            Medic medic = byId.get(id);
            if (medic != null) {
                medics.add(medic);
            }
        }

        return new PaginatedResult<>(medics, totalItems, safeSize, safePage, totalPages);
    }


    @Override
    public PaginatedResult<Patient> findPatientsByMedic(
            UUID medicId,
            String name,
            String affiliateNumber,
            String idNumber,
            String coverageName,
            String medicEmail,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE a.medic_id = :medicId");
        Map<String, Object> params = new HashMap<>();
        params.put("medicId", medicId);

        if (name != null && !name.trim().isEmpty()) {
            where.append(" AND LOWER(pu.first_name || ' ' || pu.last_name) LIKE LOWER(:name) ESCAPE '\\'");
            params.put("name", SqlLikeUtils.escapeLikePattern(name));
        }
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            where.append(" AND LOWER(p.affiliate_number) LIKE LOWER(:affiliateNumber) ESCAPE '\\'");
            params.put("affiliateNumber", SqlLikeUtils.escapeLikePattern(affiliateNumber));
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            where.append(" AND LOWER(pu.id_number) LIKE LOWER(:idNumber) ESCAPE '\\'");
            params.put("idNumber", SqlLikeUtils.escapeLikePattern(idNumber));
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            where.append(" AND LOWER(p.coverage_name) LIKE LOWER(:coverageName) ESCAPE '\\'");
            params.put("coverageName", SqlLikeUtils.escapeLikePattern(coverageName));
        }
        if (medicEmail != null && !medicEmail.trim().isEmpty()) {
            where.append(" AND EXISTS (")
                    .append("  SELECT 1 FROM medics m2")
                    .append("  INNER JOIN users mu2 ON m2.user_id = mu2.id")
                    .append("  WHERE m2.id = a.medic_id AND LOWER(mu2.email) LIKE LOWER(:medicEmail) ESCAPE '\\'")
                    .append(")");
            params.put("medicEmail", SqlLikeUtils.escapeLikePattern(medicEmail));
        }

        String countSql =
                "SELECT COUNT(DISTINCT p.id) " +
                        "FROM appointments a " +
                        "INNER JOIN patients p ON a.patient_id = p.id " +
                        "INNER JOIN users pu ON p.user_id = pu.id " +
                        where;

        Query countQuery = em.createNativeQuery(countSql);
        applyParameters(countQuery, params);
        int totalItems = ((Number) countQuery.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, safeSize, safePage, 0);
        }
        int totalPages = (int) Math.ceil((double) totalItems / safeSize);
        if (safePage > totalPages) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        String idSql =
                "SELECT CAST(p.id AS VARCHAR(36)) AS id " +
                        "FROM appointments a " +
                        "INNER JOIN patients p ON a.patient_id = p.id " +
                        "INNER JOIN users pu ON p.user_id = pu.id " +
                        where +
                        " GROUP BY p.id, pu.last_name, pu.first_name " +
                        " ORDER BY pu.last_name ASC, pu.first_name ASC, p.id ASC";

        Query idQuery = em.createNativeQuery(idSql);
        applyParameters(idQuery, params);
        idQuery.setFirstResult(offset);
        idQuery.setMaxResults(safeSize);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQuery.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();

        if (ids.isEmpty()) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        TypedQuery<Patient> dataQuery = em.createQuery(
                "SELECT p FROM Patient p " +
                        "JOIN FETCH p.user " +
                        "WHERE p.id IN :ids",
                Patient.class
        );
        dataQuery.setParameter("ids", ids);
        List<Patient> fetched = dataQuery.getResultList();

        Map<UUID, Patient> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Patient::getId, p -> p));
        List<Patient> patients = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            Patient patient = byId.get(id);
            if (patient != null) {
                patients.add(patient);
            }
        }

        return new PaginatedResult<>(patients, totalItems, safeSize, safePage, totalPages);
    }

    @Override
    public boolean isOwnedByMedicUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a " +
                        "JOIN Medic m ON a.medic.id = m.id " +
                        "JOIN User u ON m.user.id = u.id " +
                        "WHERE a.id = :appointmentId AND u.email = :username",
                Long.class);
        query.setParameter("appointmentId", appointmentId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public boolean isOwnedByPatientUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a " +
                        "JOIN Patient p ON a.patient.id = p.id " +
                        "JOIN User u ON p.user.id = u.id " +
                        "WHERE a.id = :appointmentId AND u.email = :username",
                Long.class);
        query.setParameter("appointmentId", appointmentId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public long countPendingAppointmentsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a WHERE a.medic.id = :medicId AND a.appointmentAt > :now",
                Long.class);
        query.setParameter("medicId", medicId);
        query.setParameter("now", LocalDateTime.now());

        return query.getSingleResult();
    }

    @Override
    public long countPendingAppointmentsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a WHERE a.patient.id = :patientId AND a.appointmentAt > :now",
                Long.class);
        query.setParameter("patientId", patientId);
        query.setParameter("now", LocalDateTime.now());

        return query.getSingleResult();
    }

    @Override
    public long countUniqueMedicsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(DISTINCT a.medic.id) FROM Appointment a WHERE a.patient.id = :patientId", Long.class);
        query.setParameter("patientId", patientId);

        return query.getSingleResult();
    }

    @Override
    public long countUniquePatientsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(DISTINCT a.patient.id) FROM Appointment a WHERE a.medic.id = :medicId", Long.class);
        query.setParameter("medicId", medicId);

        return query.getSingleResult();
    }

    @Override
    public boolean hasAppointmentBetweenMedicAndPatient(UUID patientId, String medicUsername) {
        if (patientId == null || medicUsername == null || medicUsername.trim().isEmpty()) {
            return false;
        }

        final TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a " +
                        "JOIN Medic m ON a.medic.id = m.id " +
                        "JOIN User u ON m.user.id = u.id " +
                        "WHERE a.patient.id = :patientId AND u.email = :medicUsername",
                Long.class);
        query.setParameter("patientId", patientId);
        query.setParameter("medicUsername", medicUsername);

        return query.getSingleResult() > 0;
    }

}
