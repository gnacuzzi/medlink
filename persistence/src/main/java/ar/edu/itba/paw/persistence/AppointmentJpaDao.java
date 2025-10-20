package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class AppointmentJpaDao implements AppointmentDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Appointment findById(UUID id) {
        if (id == null) {
            return null;
        }
        return em.find(Appointment.class, id);
    }

    @Override
    public PaginatedResult<Appointment> findAll(
            final UUID medicId,
            final UUID patientId,
            final LocalDateTime startDate,
            final LocalDateTime endDate,
            final boolean isDescending,
            final int page,
            final int pageSize) {

        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);

        final StringBuilder where = new StringBuilder(" WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (medicId != null) {
            where.append(" AND a.medic.id = :medicId");
            params.put("medicId", medicId);
        }
        if (patientId != null) {
            where.append(" AND a.patient.id = :patientId");
            params.put("patientId", patientId);
        }
        if (startDate != null) {
            where.append(" AND a.appointmentAt >= :startDate");
            params.put("startDate", startDate);
        }
        if (endDate != null) {
            where.append(" AND a.appointmentAt <= :endDate");
            params.put("endDate", endDate);
        }

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(a) FROM Appointment a" + where, Long.class);
        params.forEach(countQ::setParameter);
        final int totalItems = countQ.getSingleResult().intValue();

        final int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }
        if (p > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        final int offset = (p - 1) * ps;

        final String orderDir = isDescending ? "DESC" : "ASC";
        final TypedQuery<Object[]> idQ = em.createQuery(
            "SELECT DISTINCT a.id, a.appointmentAt " +
                "FROM Appointment a" + where +
                " ORDER BY a.appointmentAt " + orderDir + ", a.id " + orderDir,
            Object[].class);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        final List<Object[]> idRows = idQ.getResultList();
        final List<UUID> ids = new ArrayList<>(idRows.size());
        for (Object[] row : idRows) {
            ids.add((UUID) row[0]);
        }
        if (ids.isEmpty()) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        final TypedQuery<Appointment> dataQ = em.createQuery(
                "SELECT a " +
                        "FROM Appointment a " +
                        "LEFT JOIN FETCH a.medic m " +
                        "LEFT JOIN FETCH a.patient pt " +
                        "WHERE a.id IN :ids",
                Appointment.class);
        dataQ.setParameter("ids", ids);

        final List<Appointment> fetched = dataQ.getResultList();

        final Map<UUID, Appointment> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Appointment::getId, a -> a));
        final List<Appointment> appointments = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Appointment a = byId.get(id);
            if (a != null) appointments.add(a);
        }

        return new PaginatedResult<>(appointments, totalItems, ps, p, totalPages);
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
    public Appointment update(Appointment appointment) {
        if (appointment == null || appointment.getId() == null) {
            throw new IllegalArgumentException("Appointment and its ID cannot be null");
        }
        return em.merge(appointment);
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            return;
        }
        Appointment appointment = em.find(Appointment.class, id);
        if (appointment != null) {
            em.remove(appointment);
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
            final UUID patientId,
            final String specialty,
            final String licenseNumber,
            final int page,
            final int pageSize) {

        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);

        if (patientId == null) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }

        final boolean hasSpec = specialty != null && !specialty.trim().isEmpty();
        final boolean hasLic  = licenseNumber != null && !licenseNumber.trim().isEmpty();

        final StringBuilder appWhere = new StringBuilder(" WHERE a.patient.id = :patientId");
        if (hasSpec) appWhere.append(" AND LOWER(m.specialty) LIKE :spec ESCAPE '\\'");
        if (hasLic)  appWhere.append(" AND m.licenseNumber = :lic");

        final TypedQuery<Object[]> appIdQ = em.createQuery(
                "SELECT DISTINCT m.id, m.createdAt " +
                        "FROM Appointment a JOIN a.medic m" + appWhere,
                Object[].class);
        appIdQ.setParameter("patientId", patientId);
        if (hasSpec) appIdQ.setParameter("spec", containsParam(specialty));
        if (hasLic)  appIdQ.setParameter("lic", licenseNumber.trim());
        final List<Object[]> appRows = appIdQ.getResultList();

        final StringBuilder examWhere = new StringBuilder(" WHERE e.patient.id = :patientId");
        if (hasSpec) examWhere.append(" AND LOWER(m.specialty) LIKE :spec ESCAPE '\\'");
        if (hasLic)  examWhere.append(" AND m.licenseNumber = :lic");

        final TypedQuery<Object[]> examIdQ = em.createQuery(
                "SELECT DISTINCT m.id, m.createdAt " +
                        "FROM Exam e JOIN e.medic m" + examWhere,
                Object[].class);
        examIdQ.setParameter("patientId", patientId);
        if (hasSpec) examIdQ.setParameter("spec", containsParam(specialty));
        if (hasLic)  examIdQ.setParameter("lic", licenseNumber.trim());
        final List<Object[]> examRows = examIdQ.getResultList();

        final Map<UUID, LocalDateTime> byIdCreatedAt = new HashMap<>();
        for (Object[] r : appRows) byIdCreatedAt.put((UUID) r[0], (LocalDateTime) r[1]);
        for (Object[] r : examRows) byIdCreatedAt.putIfAbsent((UUID) r[0], (LocalDateTime) r[1]);

        final int totalItems = byIdCreatedAt.size();
        final int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        if (p > totalPages)   return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        final List<Map.Entry<UUID, LocalDateTime>> ordered = new ArrayList<>(byIdCreatedAt.entrySet());
        ordered.sort((a, b) -> {
            int c = b.getValue().compareTo(a.getValue());
            return (c != 0) ? c : b.getKey().compareTo(a.getKey());
        });

        final int offset = (p - 1) * ps;
        final int endIdx = Math.min(offset + ps, totalItems);
        final List<UUID> pageIds = ordered.subList(offset, endIdx).stream()
                .map(Map.Entry::getKey).toList();

        final TypedQuery<Medic> dataQ = em.createQuery(
                "SELECT m FROM Medic m JOIN FETCH m.user WHERE m.id IN :ids", Medic.class);
        dataQ.setParameter("ids", pageIds);
        final List<Medic> fetched = dataQ.getResultList();

        final Map<UUID, Medic> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Medic::getId, x -> x));
        final List<Medic> medics = new ArrayList<>(pageIds.size());
        for (UUID id : pageIds) {
            final Medic m = byId.get(id);
            if (m != null) medics.add(m);
        }

        return new PaginatedResult<>(medics, totalItems, ps, p, totalPages);
    }


    @Override
    public PaginatedResult<Patient> findPatientsByMedic(
            final UUID medicId,
            final String affiliateNumber,
            final String idNumber,
            final String coverageName,
            final String patientEmail,
            final int page,
            final int pageSize) {

        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);

        if (medicId == null) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }

        final boolean hasAff = affiliateNumber != null && !affiliateNumber.trim().isEmpty();
        final boolean hasIdN = idNumber != null && !idNumber.trim().isEmpty();
        final boolean hasCov = coverageName != null && !coverageName.trim().isEmpty();
        final boolean hasMail= patientEmail != null && !patientEmail.trim().isEmpty();

        final StringBuilder appWhere = new StringBuilder(" WHERE a.medic.id = :medicId");
        if (hasAff)  appWhere.append(" AND p.affiliateNumber = :affiliateNumber");
        if (hasIdN)  appWhere.append(" AND p.user.idNumber = :idNumber");
        if (hasCov)  appWhere.append(" AND LOWER(p.coverageName) LIKE :coverageName ESCAPE '\\'");
        if (hasMail) appWhere.append(" AND LOWER(p.user.email) LIKE :email ESCAPE '\\'");

        final TypedQuery<Object[]> appIdQ = em.createQuery(
                "SELECT DISTINCT p.id, p.createdAt " +
                        "FROM Appointment a JOIN a.patient p" + appWhere,
                Object[].class);
        appIdQ.setParameter("medicId", medicId);
        if (hasAff)  appIdQ.setParameter("affiliateNumber", affiliateNumber.trim());
        if (hasIdN)  appIdQ.setParameter("idNumber", idNumber.trim());
        if (hasCov)  appIdQ.setParameter("coverageName", containsParam(coverageName));
        if (hasMail) appIdQ.setParameter("email",        containsParam(patientEmail));
        final List<Object[]> appRows = appIdQ.getResultList();

        final StringBuilder examWhere = new StringBuilder(" WHERE e.medic.id = :medicId");
        if (hasAff)  examWhere.append(" AND p.affiliateNumber = :affiliateNumber");
        if (hasIdN)  examWhere.append(" AND p.user.idNumber = :idNumber");
        if (hasCov)  examWhere.append(" AND LOWER(p.coverageName) LIKE :coverageName ESCAPE '\\'");
        if (hasMail) examWhere.append(" AND LOWER(p.user.email) LIKE :email ESCAPE '\\'");

        final TypedQuery<Object[]> examIdQ = em.createQuery(
                "SELECT DISTINCT p.id, p.createdAt " +
                        "FROM Exam e JOIN e.patient p" + examWhere,
                Object[].class);
        examIdQ.setParameter("medicId", medicId);
        if (hasAff)  examIdQ.setParameter("affiliateNumber", affiliateNumber.trim());
        if (hasIdN)  examIdQ.setParameter("idNumber", idNumber.trim());
        if (hasCov)  examIdQ.setParameter("coverageName", containsParam(coverageName));
        if (hasMail) examIdQ.setParameter("email",        containsParam(patientEmail));
        final List<Object[]> examRows = examIdQ.getResultList();

        final Map<UUID, LocalDateTime> byIdCreatedAt = new HashMap<>();
        for (Object[] r : appRows)  byIdCreatedAt.put((UUID) r[0], (LocalDateTime) r[1]);
        for (Object[] r : examRows) byIdCreatedAt.putIfAbsent((UUID) r[0], (LocalDateTime) r[1]);

        final int totalItems = byIdCreatedAt.size();
        final int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        if (p > totalPages)   return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        final List<Map.Entry<UUID, LocalDateTime>> ordered = new ArrayList<>(byIdCreatedAt.entrySet());
        ordered.sort((a, b) -> {
            int c = b.getValue().compareTo(a.getValue()); // createdAt DESC
            return (c != 0) ? c : b.getKey().compareTo(a.getKey()); // id DESC
        });

        final int offset = (p - 1) * ps;
        final int endIdx = Math.min(offset + ps, totalItems);
        final List<UUID> pageIds = ordered.subList(offset, endIdx).stream()
                .map(Map.Entry::getKey).toList();

        final TypedQuery<Patient> dataQ = em.createQuery(
                "SELECT p FROM Patient p JOIN FETCH p.user WHERE p.id IN :ids", Patient.class);
        dataQ.setParameter("ids", pageIds);
        final List<Patient> fetched = dataQ.getResultList();

        final Map<UUID, Patient> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Patient::getId, x -> x));
        final List<Patient> patients = new ArrayList<>(pageIds.size());
        for (UUID id : pageIds) {
            final Patient pt = byId.get(id);
            if (pt != null) patients.add(pt);
        }

        return new PaginatedResult<>(patients, totalItems, ps, p, totalPages);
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

    private static String containsParam(final String raw) {
        final String s = raw.trim().toLowerCase(Locale.ROOT);
        final String escaped = s
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
