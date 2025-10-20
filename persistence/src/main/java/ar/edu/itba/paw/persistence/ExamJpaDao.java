package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Repository
public class ExamJpaDao implements ExamDao {

    @PersistenceContext
    private EntityManager em;

    private final FileDao fileDao;

    @Autowired
    public ExamJpaDao(FileDao fileDao) {
        this.fileDao = fileDao;
    }

    @Override
    public Exam findById(UUID id) {
        if (id == null) {
            return null;
        }

        Exam exam = em.find(Exam.class, id);
        if (exam != null) {
            if (exam.getOrderFolderId() != null) {
                exam.setOrderFiles(fileDao.findByFolderId(exam.getOrderFolderId()));
            }
            if (exam.getResultFolderId() != null) {
                exam.setResultFiles(fileDao.findByFolderId(exam.getResultFolderId()));
            }
        }

        return exam;
    }

    @Override
    public List<Exam> findAll(UUID appointmentId, UUID patientId, String type) {
        final StringBuilder jpql = new StringBuilder("SELECT e FROM Exam e WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (appointmentId != null) {
            jpql.append(" AND e.appointment.id = :appointmentId");
            params.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            jpql.append(" AND e.patient.id = :patientId");
            params.put("patientId", patientId);
        }
        if (type != null && !type.trim().isEmpty()) {
            jpql.append(" AND LOWER(e.type) LIKE :type");
            params.put("type", containsParam(type));
        }

        jpql.append(" ORDER BY e.createdAt DESC");

        final TypedQuery<Exam> query = em.createQuery(jpql.toString(), Exam.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    public PaginatedResult<Exam> findAllPaginated(
            final UUID appointmentId,
            final UUID patientId,
            final String type,
            final int page,
            final int pageSize,
            final UUID medicId) {

        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);

        final StringBuilder where = new StringBuilder(" WHERE 1=1");
        final Map<String, Object> params = new HashMap<>();

        if (appointmentId != null) {
            where.append(" AND e.appointment.id = :appointmentId");
            params.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            where.append(" AND e.patient.id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND e.medic.id = :medicId");
            params.put("medicId", medicId);
        }
        if (type != null && !type.trim().isEmpty()) {
            where.append(" AND LOWER(e.type) LIKE :type ESCAPE '\\'");
            params.put("type", containsParam(type));
        }

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(e) FROM Exam e LEFT JOIN e.appointment a" + where, Long.class);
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

        final TypedQuery<Object[]> idQ = em.createQuery(
            "SELECT DISTINCT e.id, e.createdAt " +
                "FROM Exam e LEFT JOIN e.appointment a" + where +
                " ORDER BY e.createdAt DESC, e.id DESC",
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

        final TypedQuery<Exam> dataQ = em.createQuery(
                "SELECT e " +
                        "FROM Exam e " +
                        "LEFT JOIN FETCH e.appointment a " +
                        "LEFT JOIN FETCH e.patient pt " +
                        "LEFT JOIN FETCH e.medic md " +
                        "WHERE e.id IN :ids",
                Exam.class);
        dataQ.setParameter("ids", ids);

        final List<Exam> fetched = dataQ.getResultList();

        final Map<UUID, Exam> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Exam::getId, e -> e));
        final List<Exam> exams = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Exam e = byId.get(id);
            if (e != null) exams.add(e);
        }

        return new PaginatedResult<>(exams, totalItems, ps, p, totalPages);
    }

    @Override
    public Exam create(Exam exam, UUID orderFolderId, UUID resultFolderId) {
        if (exam == null) {
            throw new IllegalArgumentException("Exam cannot be null");
        }

        exam.setOrderFolderId(orderFolderId);
        exam.setResultFolderId(resultFolderId);

        em.persist(exam);
        return exam;
    }

    @Override
    public UUID getResultsFolderId(UUID examId) {
        if (examId == null) {
            return null;
        }

        TypedQuery<UUID> query = em.createQuery(
                "SELECT e.resultFolderId FROM Exam e WHERE e.id = :examId", UUID.class);
        query.setParameter("examId", examId);

        List<UUID> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public boolean isFileOwnedByMedicUsername(UUID fileId, String username) {
        if (fileId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e JOIN e.medic m JOIN m.user u JOIN File f ON f.folderId = e.orderFolderId OR f.folderId = e.resultFolderId "
                        +
                        "WHERE f.id = :fileId AND u.email = :username",
                Long.class);
        query.setParameter("fileId", fileId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public boolean isFileOwnedByPatientUsername(UUID fileId, String username) {
        if (fileId == null || username == null || username.trim().isEmpty()) {
            return false;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e JOIN e.patient p JOIN p.user u JOIN File f ON f.folderId = e.orderFolderId OR f.folderId = e.resultFolderId "
                        +
                        "WHERE f.id = :fileId AND u.email = :username",
                Long.class);
        query.setParameter("fileId", fileId);
        query.setParameter("username", username);

        return query.getSingleResult() > 0;
    }

    @Override
    public boolean hasExamBetweenMedicAndPatient(UUID patientId, String medicEmail) {
        if (patientId == null || medicEmail == null || medicEmail.trim().isEmpty()) {
            return false;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e JOIN e.patient p JOIN e.medic m JOIN m.user u WHERE p.id = :patientId AND u.email = :medicEmail",
                Long.class);
        query.setParameter("patientId", patientId);
        query.setParameter("medicEmail", medicEmail);

        return query.getSingleResult() > 0;
    }

    @Override
    public long countPendingExamsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e WHERE e.medic.id = :medicId AND e.resultResponse IS NULL", Long.class);
        query.setParameter("medicId", medicId);

        return query.getSingleResult();
    }

    @Override
    public long countPendingExamsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e WHERE e.patient.id = :patientId AND e.resultResponse IS NULL", Long.class);
        query.setParameter("patientId", patientId);

        return query.getSingleResult();
    }

    @Override
    public PaginatedResult<Exam> findPendingObservationsExamsByMedic(UUID medicId, int page, int pageSize) {
        if (medicId == null) {
            throw new IllegalArgumentException("Medic ID cannot be null");
        }

        final int ps = Math.max(1, pageSize);
        final int p  = Math.max(1, page);

        final String whereClause =
                " WHERE e.medic.id = :medicId " +
                        "   AND e.resultFolderId IS NOT NULL " +
                        "   AND EXISTS (SELECT 1 FROM File f WHERE f.folderId = e.resultFolderId) " +
                        "   AND (e.resultResponse IS NULL OR e.resultResponse = '')";

        final TypedQuery<Long> countQ = em.createQuery(
                "SELECT COUNT(e) FROM Exam e" + whereClause, Long.class);
        countQ.setParameter("medicId", medicId);
        final int totalItems = countQ.getSingleResult().intValue();

        final int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (totalItems == 0) {
            return new PaginatedResult<>(List.of(), 0, ps, p, 0);
        }
        if (p > totalPages) {
            return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);
        }

        final int offset = (p - 1) * ps;

        final TypedQuery<Object[]> idQ = em.createQuery(
            "SELECT DISTINCT e.id, e.createdAt " +
                "FROM Exam e" + whereClause +
                " ORDER BY e.createdAt DESC, e.id DESC",
            Object[].class);
        idQ.setParameter("medicId", medicId);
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

        final TypedQuery<Exam> dataQ = em.createQuery(
                "SELECT e " +
                        "FROM Exam e " +
                        "LEFT JOIN FETCH e.appointment a " +
                        "LEFT JOIN FETCH e.patient pt " +
                        "LEFT JOIN FETCH e.medic md " +
                        "WHERE e.id IN :ids",
                Exam.class);
        dataQ.setParameter("ids", ids);

        final List<Exam> fetched = dataQ.getResultList();

        final Map<UUID, Exam> byId = fetched.stream()
                .collect(java.util.stream.Collectors.toMap(Exam::getId, e -> e));
        final List<Exam> exams = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            final Exam e = byId.get(id);
            if (e != null) exams.add(e);
        }

        return new PaginatedResult<>(exams, totalItems, ps, p, totalPages);
    }

    @Override
    public long countPendingObservationsExamsByMedic(UUID medicId) {
        if (medicId == null) {
            throw new IllegalArgumentException("Medic ID cannot be null");
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Exam e WHERE e.medic.id = :medicId AND e.resultFolderId IS NOT NULL " +
                "AND EXISTS (SELECT 1 FROM File f WHERE f.folderId = e.resultFolderId) " +
                "AND (e.resultResponse IS NULL OR e.resultResponse = '')", Long.class);
        query.setParameter("medicId", medicId);

        return query.getSingleResult();
    }

    @Override
    public Exam update(UUID id, Exam exam) {
        if (id == null || exam == null) {
            throw new IllegalArgumentException("ID and Exam cannot be null");
        }

        Exam existingExam = em.find(Exam.class, id);
        if (existingExam == null) {
            return null;
        }

        // Actualizar campos del examen existente
        existingExam.setDescription(exam.getDescription());
        existingExam.setType(exam.getType());
        existingExam.setResultResponse(exam.getResultResponse());

        return em.merge(existingExam);
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            return;
        }
        Exam exam = em.find(Exam.class, id);
        if (exam != null) {
            em.remove(exam);
        }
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
