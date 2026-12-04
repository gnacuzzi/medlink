package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.utils.SqlLikeUtils;
import ar.edu.itba.paw.persistence.utils.RowLocks;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PatientJpaDao implements PatientDao {

    private static final String PATIENT_WITH_USER = "SELECT p FROM Patient p JOIN FETCH p.user ";

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Patient> findByUserId(UUID userId) {
        TypedQuery<Patient> query = em.createQuery(
            "SELECT p FROM Patient p WHERE p.user.id = :userId", Patient.class);
        query.setParameter("userId", userId);
        
        List<Patient> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Optional<Patient> findByIdForUpdate(final UUID id) {
        return RowLocks.findByIdForUpdate(em, Patient.class, id);
    }

    @Override
    public void refreshAfterUpdate(final Patient patient) {
        // Use the revision assigned by the database trigger.
        em.flush();
        em.refresh(patient);
    }

    @Override
    public Optional<Patient> findById(UUID id) {
        return Optional.ofNullable(em.find(Patient.class, id));
    }

    @Override
    public Optional<Patient> findDetailById(final UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Patient ID cannot be null");
        }
        return em.createQuery(PATIENT_WITH_USER + "WHERE p.id = :id", Patient.class)
                .setParameter("id", id)
                .getResultList().stream().findFirst();
    }

    @Override
    public Optional<Patient> findByEmail(String email) {
        TypedQuery<Patient> query = em.createQuery(
            "SELECT p FROM Patient p WHERE p.user.email = :email", Patient.class);
        query.setParameter("email", email);
        
        List<Patient> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Optional<Patient> findByAffiliateNumber(String affiliateNumber) {
        if (affiliateNumber == null || affiliateNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        return em.createQuery(
                        "SELECT p FROM Patient p WHERE p.affiliateNumber = :affiliateNumber",
                        Patient.class)
                .setParameter("affiliateNumber", affiliateNumber.trim())
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public PaginatedResult<Patient> findAll(
            UUID userId,
            String name,
            String affiliateNumber,
            String idNumber,
            String coverageName,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset   = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            where.append(" AND p.user_id = :userId");
            params.put("userId", userId);
        }
        if (name != null && !name.trim().isEmpty()) {
            where.append(" AND LOWER(u.first_name || ' ' || u.last_name) LIKE LOWER(:name) ESCAPE '\\'");
            params.put("name", SqlLikeUtils.escapeLikePattern(name));
        }
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            where.append(" AND LOWER(p.affiliate_number) LIKE LOWER(:affiliateNumber) ESCAPE '\\'");
            params.put("affiliateNumber", SqlLikeUtils.escapeLikePattern(affiliateNumber));
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            where.append(" AND LOWER(u.id_number) LIKE LOWER(:idNumber) ESCAPE '\\'");
            params.put("idNumber", SqlLikeUtils.escapeLikePattern(idNumber));
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            where.append(" AND LOWER(p.coverage_name) LIKE LOWER(:coverageName) ESCAPE '\\'");
            params.put("coverageName", SqlLikeUtils.escapeLikePattern(coverageName));
        }

        String countSql =
                "SELECT COUNT(*) " +
                        "FROM patients p INNER JOIN users u ON p.user_id = u.id" +
                        where;

        Query countQ = em.createNativeQuery(countSql);
        params.forEach(countQ::setParameter);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, safeSize, safePage, 0);

        int totalPages = (int) Math.ceil((double) totalItems / safeSize);
        if (safePage > totalPages) return new PaginatedResult<>(List.of(), totalItems, safeSize, safePage, totalPages);

        String idSql =
                "SELECT CAST(p.id AS VARCHAR(36)) AS id " +
                        "FROM patients p INNER JOIN users u ON p.user_id = u.id" +
                        where +
                        " ORDER BY p.created_at DESC, p.id DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(safeSize);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQ.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) return new PaginatedResult<>(List.of(), totalItems, safeSize, safePage, totalPages);

        TypedQuery<Patient> dataQ = em.createQuery(
                PATIENT_WITH_USER + "WHERE p.id IN :ids", Patient.class);
        dataQ.setParameter("ids", ids);
        List<Patient> fetched = dataQ.getResultList();

        Map<UUID, Patient> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Patient::getId, p -> p));
        List<Patient> patients = new java.util.ArrayList<>(ids.size());
        for (UUID id : ids) {
            Patient patient = byId.get(id);
            if (patient != null) {
                patients.add(patient);
            }
        }

        return new PaginatedResult<>(patients, totalItems, safeSize, safePage, totalPages);
    }

    @Override
    public Patient create(UUID userId, String coverageName, String coveragePlan, String affiliateNumber) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        User user = em.getReference(User.class, userId);
        Patient patient = new Patient(user, coverageName, coveragePlan, affiliateNumber);
        em.persist(patient);
        return patient;
    }

    @Override
    public Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber) {
        if (id == null) {
            throw new IllegalArgumentException("Patient ID cannot be null");
        }
        Patient patient = em.find(Patient.class, id);
        if (patient == null) {
            throw new IllegalArgumentException("Patient not found with ID: " + id);
        }
        if (coverageName != null) {
            patient.setCoverageName(coverageName);
        }
        if (coveragePlan != null) {
            patient.setCoveragePlan(coveragePlan);
        }
        if (affiliateNumber != null) {
            patient.setAffiliateNumber(affiliateNumber);
        }
        return em.merge(patient);
    }

    @Override
    public boolean isAffiliateNumberTaken(String affiliateNumber, UUID excludePatientId) {
        if (affiliateNumber == null || affiliateNumber.trim().isEmpty()) {
            return false;
        }

        final Long count;

        if (excludePatientId == null) {
            count = em.createQuery(
                            "SELECT COUNT(p) " +
                                    "FROM Patient p " +
                                    "WHERE p.affiliateNumber = :affiliateNumber",
                            Long.class)
                    .setParameter("affiliateNumber", affiliateNumber.trim())
                    .getSingleResult();
        } else {
            count = em.createQuery(
                            "SELECT COUNT(p) " +
                                    "FROM Patient p " +
                                    "WHERE p.affiliateNumber = :affiliateNumber " +
                                    "AND p.id <> :excludeId",
                            Long.class)
                    .setParameter("affiliateNumber", affiliateNumber.trim())
                    .setParameter("excludeId", excludePatientId)
                    .getSingleResult();
        }

        return count != null && count > 0;
    }

    @Override
    public Optional<PatientStats> getStats(final UUID patientId) {
        if (patientId == null) {
            return Optional.empty();
        }
        final Query query = em.createNativeQuery(
                "SELECT " +
                        "(SELECT COUNT(DISTINCT a.medic_id) FROM appointments a WHERE a.patient_id = p.id) AS unique_medics_count, " +
                        "(SELECT COUNT(*) FROM appointments a WHERE a.patient_id = p.id AND a.appointment_at > CURRENT_TIMESTAMP) AS upcoming_appointments_count, " +
                        "(SELECT COUNT(*) FROM exams e WHERE e.patient_id = p.id AND e.result_response IS NULL) AS pending_exams_count, " +
                        "(SELECT COUNT(*) FROM prescriptions pr WHERE pr.patient_id = p.id AND pr.is_bought = FALSE) AS active_prescriptions_count " +
                        "FROM patients p WHERE p.id = :patientId");
        query.setParameter("patientId", patientId);
        @SuppressWarnings("unchecked")
        final List<Object[]> rows = query.getResultList();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        final Object[] row = rows.get(0);
        return Optional.of(new PatientStats(
                ((Number) row[0]).longValue(), ((Number) row[1]).longValue(),
                ((Number) row[2]).longValue(), ((Number) row[3]).longValue()
        ));
    }
}
