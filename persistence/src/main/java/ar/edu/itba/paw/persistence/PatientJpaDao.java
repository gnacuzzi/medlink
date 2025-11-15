package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PatientJpaDao implements PatientDao {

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
    public Optional<Patient> findById(UUID id) {
        return Optional.ofNullable(em.find(Patient.class, id));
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
    public List<Patient> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName) {
        final StringBuilder jpql = new StringBuilder("SELECT p FROM Patient p WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            jpql.append(" AND p.user.id = :userId");
            params.put("userId", userId);
        }
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            jpql.append(" AND LOWER(p.affiliateNumber) LIKE :affiliateNumber");
            params.put("affiliateNumber", containsParam(affiliateNumber));
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            jpql.append(" AND LOWER(p.user.idNumber) LIKE :idNumber");
            params.put("idNumber", containsParam(idNumber));
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            jpql.append(" AND LOWER(p.coverageName) LIKE :coverageName");
            params.put("coverageName", containsParam(coverageName));
        }

        jpql.append(" ORDER BY p.user.lastName, p.user.firstName");

        final TypedQuery<Patient> query = em.createQuery(jpql.toString(), Patient.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    public PaginatedResult<Patient> findAllPaginated(
            UUID userId,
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
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            where.append(" AND p.affiliate_number LIKE :affiliateNumber");
            params.put("affiliateNumber", "%" + affiliateNumber.trim() + "%");
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            where.append(" AND u.id_number LIKE :idNumber");
            params.put("idNumber", "%" + idNumber.trim() + "%");
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            where.append(" AND LOWER(p.coverage_name) LIKE LOWER(:coverageName)");
            params.put("coverageName", "%" + coverageName.trim() + "%");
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

        String idSql =
                "SELECT CAST(p.id AS VARCHAR(36)) AS id " +
                        "FROM patients p INNER JOIN users u ON p.user_id = u.id" +
                        where +
                        " ORDER BY p.created_at DESC";

        Query idQ = em.createNativeQuery(idSql);
        params.forEach(idQ::setParameter);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(safeSize);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQ.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) return new PaginatedResult<>(List.of(), totalItems, safeSize, safePage, totalPages);

        TypedQuery<Patient> dataQ = em.createQuery(
                "SELECT p FROM Patient p " +
                        "WHERE p.id IN :ids " +
                        "ORDER BY p.createdAt DESC",
                Patient.class
        );
        dataQ.setParameter("ids", ids);
        List<Patient> patients = dataQ.getResultList();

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
    public void delete(UUID id) {
        Patient patient = em.find(Patient.class, id);
        if (patient != null) {
            em.remove(patient);
        }
    }

    private static String containsParam(final String raw) {
        final String s = raw.trim().toLowerCase(java.util.Locale.ROOT);
        final String escaped = s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
