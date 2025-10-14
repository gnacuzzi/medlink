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

        final int ps = Math.max(1, pageSize);
        final int p = Math.max(1, page);
        final int totalPages = (int) Math.ceil((double) totalItems / ps);

        final String order = isDescending ? "DESC" : "ASC";
        final TypedQuery<Appointment> dataQ = em.createQuery(
                "SELECT a FROM Appointment a" + where + " ORDER BY a.appointmentAt " + order,
                Appointment.class);
        params.forEach(dataQ::setParameter);
        dataQ.setFirstResult((p - 1) * ps);
        dataQ.setMaxResults(ps);

        return new PaginatedResult<>(dataQ.getResultList(), totalItems, ps, p, totalPages);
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

        if (patientId == null) {
            return new PaginatedResult<>(List.of(), 0, pageSize, page, 0);
        }

        final StringBuilder appointmentWhere = new StringBuilder(" WHERE a.patient.id = :patientId");
        final Map<String, Object> params = new HashMap<>();
        params.put("patientId", patientId);

        if (specialty != null && !specialty.trim().isEmpty()) {
            appointmentWhere.append(" AND LOWER(m.specialty) LIKE :spec ESCAPE '\\'");
            params.put("spec", containsParam(specialty));
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            appointmentWhere.append(" AND m.licenseNumber = :lic");
            params.put("lic", licenseNumber.trim());
        }

        // Get medics from appointments
        final TypedQuery<Medic> appointmentQuery = em.createQuery(
                "SELECT DISTINCT m FROM Appointment a JOIN a.medic m" + appointmentWhere +
                        " ORDER BY m.createdAt DESC",
                Medic.class);
        params.forEach(appointmentQuery::setParameter);
        List<Medic> appointmentMedics = appointmentQuery.getResultList();

        // Get medics from exams
        final StringBuilder examWhere = new StringBuilder(" WHERE e.patient.id = :patientId");
        if (specialty != null && !specialty.trim().isEmpty()) {
            examWhere.append(" AND LOWER(m.specialty) LIKE :spec ESCAPE '\\'");
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            examWhere.append(" AND m.licenseNumber = :lic");
        }

        final TypedQuery<Medic> examQuery = em.createQuery(
                "SELECT DISTINCT m FROM Exam e JOIN e.medic m" + examWhere +
                        " ORDER BY m.createdAt DESC",
                Medic.class);
        params.forEach(examQuery::setParameter);
        List<Medic> examMedics = examQuery.getResultList();

        // Combine and deduplicate
        Set<Medic> allMedics = new HashSet<>();
        allMedics.addAll(appointmentMedics);
        allMedics.addAll(examMedics);

        // Sort by creation date (newest first)
        List<Medic> sortedMedics = allMedics.stream()
                .sorted(Comparator.comparing(Medic::getCreatedAt).reversed())
                .collect(Collectors.toList());

        final int totalItems = sortedMedics.size();
        final int ps = Math.max(1, pageSize);
        final int p = Math.max(1, page);
        final int totalPages = (int) Math.ceil((double) totalItems / ps);

        // Apply pagination
        int startIndex = (p - 1) * ps;
        int endIndex = Math.min(startIndex + ps, totalItems);
        List<Medic> paginatedMedics = startIndex < totalItems ? sortedMedics.subList(startIndex, endIndex)
                : new ArrayList<>();

        return new PaginatedResult<>(paginatedMedics, totalItems, ps, p, totalPages);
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

        if (medicId == null) {
            return new PaginatedResult<>(List.of(), 0, pageSize, page, 0);
        }

        final StringBuilder appointmentWhere = new StringBuilder(" WHERE a.medic.id = :medicId");
        final Map<String, Object> params = new HashMap<>();
        params.put("medicId", medicId);

        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            appointmentWhere.append(" AND p.affiliateNumber = :affiliateNumber");
            params.put("affiliateNumber", affiliateNumber.trim());
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            appointmentWhere.append(" AND p.user.idNumber = :idNumber");
            params.put("idNumber", idNumber.trim());
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            appointmentWhere.append(" AND LOWER(p.coverageName) LIKE :coverageName ESCAPE '\\'");
            params.put("coverageName", containsParam(coverageName));
        }
        if (patientEmail != null && !patientEmail.trim().isEmpty()) {
            appointmentWhere.append(" AND LOWER(p.user.email) LIKE :email ESCAPE '\\'");
            params.put("email", containsParam(patientEmail));
        }

        // Get patients from appointments
        final TypedQuery<Patient> appointmentQuery = em.createQuery(
                "SELECT DISTINCT p FROM Appointment a JOIN a.patient p" + appointmentWhere +
                        " ORDER BY p.createdAt DESC",
                Patient.class);
        params.forEach(appointmentQuery::setParameter);
        List<Patient> appointmentPatients = appointmentQuery.getResultList();

        // Get patients from exams
        final StringBuilder examWhere = new StringBuilder(" WHERE e.medic.id = :medicId");
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            examWhere.append(" AND p.affiliateNumber = :affiliateNumber");
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            examWhere.append(" AND p.user.idNumber = :idNumber");
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            examWhere.append(" AND LOWER(p.coverageName) LIKE :coverageName ESCAPE '\\'");
        }
        if (patientEmail != null && !patientEmail.trim().isEmpty()) {
            examWhere.append(" AND LOWER(p.user.email) LIKE :email ESCAPE '\\'");
        }

        final TypedQuery<Patient> examQuery = em.createQuery(
                "SELECT DISTINCT p FROM Exam e JOIN e.patient p" + examWhere +
                        " ORDER BY p.createdAt DESC",
                Patient.class);
        params.forEach(examQuery::setParameter);
        List<Patient> examPatients = examQuery.getResultList();

        // Combine and deduplicate
        Set<Patient> allPatients = new HashSet<>();
        allPatients.addAll(appointmentPatients);
        allPatients.addAll(examPatients);

        // Sort by creation date (newest first)
        List<Patient> sortedPatients = allPatients.stream()
                .sorted(Comparator.comparing(Patient::getCreatedAt).reversed())
                .collect(Collectors.toList());

        final int totalItems = sortedPatients.size();
        final int ps = Math.max(1, pageSize);
        final int pnum = Math.max(1, page);
        final int totalPages = (int) Math.ceil((double) totalItems / ps);

        // Apply pagination
        int startIndex = (pnum - 1) * ps;
        int endIndex = Math.min(startIndex + ps, totalItems);
        List<Patient> paginatedPatients = startIndex < totalItems ? sortedPatients.subList(startIndex, endIndex)
                : new ArrayList<>();

        return new PaginatedResult<>(paginatedPatients, totalItems, ps, pnum, totalPages);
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
