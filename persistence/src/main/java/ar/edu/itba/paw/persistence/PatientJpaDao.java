package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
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
import java.util.UUID;

@Repository
public class PatientJpaDao implements PatientDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Patient findByUserId(UUID userId) {
        TypedQuery<Patient> query = em.createQuery(
            "SELECT p FROM Patient p WHERE p.user.id = :userId", Patient.class);
        query.setParameter("userId", userId);
        
        List<Patient> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public Patient findById(UUID id) {
        return em.find(Patient.class, id);
    }

    @Override
    public Patient findByEmail(String email) {
        TypedQuery<Patient> query = em.createQuery(
            "SELECT p FROM Patient p WHERE p.user.email = :email", Patient.class);
        query.setParameter("email", email);
        
        List<Patient> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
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

    //todo: no se si se puede devolver eso o es una lista lo que hay que devolver
    @Override
    public PaginatedResult<Patient> findAllPaginated(
            UUID userId,
            String affiliateNumber,
            String idNumber,
            String coverageName,
            int page,
            int pageSize
    ) {
        final int safePageSize = Math.max(1, pageSize);
        final int safePage = Math.max(1, page);

        final StringBuilder where = new StringBuilder(" WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (userId != null) {
            where.append(" AND p.user.id = :userId");
            params.put("userId", userId);
        }
        if (affiliateNumber != null && !affiliateNumber.isBlank()) {
            where.append(" AND LOWER(p.affiliateNumber) LIKE :affiliateNumber ESCAPE '\\'");
            params.put("affiliateNumber", containsParam(affiliateNumber));
        }
        if (idNumber != null && !idNumber.isBlank()) {
            where.append(" AND LOWER(u.idNumber) LIKE :idNumber ESCAPE '\\'");
            params.put("idNumber", containsParam(idNumber));
        }
        if (coverageName != null && !coverageName.isBlank()) {
            where.append(" AND LOWER(p.coverageName) LIKE :coverageName ESCAPE '\\'");
            params.put("coverageName", containsParam(coverageName));
        }

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(p) FROM Patient p JOIN p.user u" + where, Long.class);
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
            "SELECT DISTINCT p.id, u.lastName, u.firstName " +
                "FROM Patient p JOIN p.user u" + where +
                " ORDER BY u.lastName ASC, u.firstName ASC, p.id ASC", Object[].class);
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

        final TypedQuery<Patient> dataQ = em.createQuery(
                "SELECT p FROM Patient p JOIN FETCH p.user WHERE p.id IN :ids", Patient.class);
        dataQ.setParameter("ids", ids);
        final List<Patient> unsorted = dataQ.getResultList();

        final Map<UUID, Patient> byId = unsorted.stream()
                .collect(java.util.stream.Collectors.toMap(Patient::getId, p -> p));
        final List<Patient> patients = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Patient p = byId.get(id);
            if (p != null) patients.add(p);
        }

        return new PaginatedResult<>(patients, totalItems, safePageSize, safePage, totalPages);
    }

    @Override
    public Patient create(Patient patient) {
        em.persist(patient);
        return patient;
    }

    @Override
    public Patient update(Patient patient) {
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
