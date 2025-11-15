package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.persistence.utils.SqlLikeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.*;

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
    public Optional<Exam> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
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

        return Optional.ofNullable(exam);
    }

    @Override
    public List<Exam> findAll(UUID appointmentId, UUID patientId, String type, ExamStatus status) {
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
            jpql.append(" AND LOWER(e.type) LIKE :type ESCAPE '\\'");
            params.put("type", SqlLikeUtils.escapeLikePattern(type));
        }
        if (status != null) {
            jpql.append(" AND e.status = :status");
            params.put("status", status);
        }

        jpql.append(" ORDER BY e.createdAt DESC");

        final TypedQuery<Exam> query = em.createQuery(jpql.toString(), Exam.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    @Override
    public PaginatedResult<Exam> findAllPaginated(
            UUID appointmentId,
            UUID patientId,
            String type,
            UUID medicId,
            ExamStatus status,
            int page,
            int pageSize
    ) {
        final int safePage = PaginationConstants.safePage(page);
        final int safeSize = PaginationConstants.safePageSize(pageSize);
        final int offset   = PaginationConstants.calculateOffset(page, pageSize);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (appointmentId != null) {
            where.append(" AND e.appointment_id = :appointmentId");
            params.put("appointmentId", appointmentId);
        }
        if (patientId != null) {
            where.append(" AND e.patient_id = :patientId");
            params.put("patientId", patientId);
        }
        if (medicId != null) {
            where.append(" AND e.medic_id = :medicId");
            params.put("medicId", medicId);
        }
        if (type != null && !type.trim().isEmpty()) {
            where.append(" AND LOWER(e.type) LIKE LOWER(:type) ESCAPE '\\'");
            params.put("type", SqlLikeUtils.escapeLikePattern(type));
        }
        if (status != null) {
            where.append(" AND e.status = :status");
            params.put("status", status.name());
        }

        String countSql = "SELECT COUNT(*) FROM exams e" + where;
        Query countQuery = em.createNativeQuery(countSql);
        params.forEach(countQuery::setParameter);
        int totalItems = ((Number) countQuery.getSingleResult()).intValue();
        if (totalItems == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, safeSize, safePage, 0);
        }
        int totalPages = (int) Math.ceil((double) totalItems / safeSize);

        String idSql =
                "SELECT CAST(e.id AS VARCHAR(36)) AS id FROM exams e" +
                        where +
                        " ORDER BY e.created_at DESC";
        Query idQuery = em.createNativeQuery(idSql);
        params.forEach(idQuery::setParameter);
        idQuery.setFirstResult(offset);
        idQuery.setMaxResults(safeSize);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQuery.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();
        if (ids.isEmpty()) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safeSize, safePage, totalPages);
        }

        TypedQuery<Exam> dataQuery = em.createQuery(
                "SELECT e FROM Exam e " +
                        "WHERE e.id IN :ids " +
                        "ORDER BY e.createdAt DESC",
                Exam.class
        );
        dataQuery.setParameter("ids", ids);
        List<Exam> exams = dataQuery.getResultList();

        return new PaginatedResult<>(exams, totalItems, safeSize, safePage, totalPages);
    }


    @Override
    public Exam create(UUID patientId, UUID medicId, UUID appointmentId, 
                       String description, String type, 
                       UUID orderFolderId, UUID resultFolderId) {
        if (patientId == null || medicId == null || description == null) {
            throw new IllegalArgumentException("PatientId, MedicId and Description cannot be null");
        }

        Exam exam = new Exam();
        
        exam.setPatient(em.getReference(ar.edu.itba.paw.model.Patient.class, patientId));
        exam.setMedic(em.getReference(ar.edu.itba.paw.model.Medic.class, medicId));
        
        if (appointmentId != null) {
            exam.setAppointment(em.getReference(ar.edu.itba.paw.model.Appointment.class, appointmentId));
        }
        
        exam.setDescription(description);
        exam.setType(type);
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
    public long countUniqueMedicsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(DISTINCT e.medic.id) FROM Exam e WHERE e.patient.id = :patientId", Long.class);
        query.setParameter("patientId", patientId);

        return query.getSingleResult();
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
        if (medicId == null) throw new IllegalArgumentException("Medic ID cannot be null");

        final int ps = PaginationConstants.safePageSize(pageSize);
        final int p  = PaginationConstants.safePage(page);
        final int offset = PaginationConstants.calculateOffset(page, pageSize);

        final String countSql =
                "SELECT COUNT(*) " +
                        "FROM exams e " +
                        "WHERE e.medic_id = :medicId " +
                        "  AND e.result_folder_id IS NOT NULL " +
                        "  AND EXISTS (SELECT 1 FROM folder_files f WHERE f.folder_id = e.result_folder_id) " +
                        "  AND (e.result_response IS NULL OR TRIM(e.result_response) = '')";

        Query countQ = em.createNativeQuery(countSql);
        countQ.setParameter("medicId", medicId);
        int totalItems = ((Number) countQ.getSingleResult()).intValue();
        if (totalItems == 0) return new PaginatedResult<>(List.of(), 0, ps, p, 0);

        int totalPages = (int) Math.ceil((double) totalItems / ps);
        if (p > totalPages) return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        final String idSql =
                "SELECT CAST(e.id AS VARCHAR(36)) AS id " +
                        "FROM exams e " +
                        "WHERE e.medic_id = :medicId " +
                        "  AND e.result_folder_id IS NOT NULL " +
                        "  AND EXISTS (SELECT 1 FROM folder_files f WHERE f.folder_id = e.result_folder_id) " +
                        "  AND (e.result_response IS NULL OR TRIM(e.result_response) = '') " +
                        "ORDER BY e.created_at DESC, e.id DESC";

        Query idQ = em.createNativeQuery(idSql);
        idQ.setParameter("medicId", medicId);
        idQ.setFirstResult(offset);
        idQ.setMaxResults(ps);

        @SuppressWarnings("unchecked")
        List<String> raw = (List<String>) idQ.getResultList();
        List<UUID> ids = raw.stream().map(UUID::fromString).toList();

        if (ids.isEmpty()) return new PaginatedResult<>(List.of(), totalItems, ps, p, totalPages);

        TypedQuery<Exam> dataQ = em.createQuery(
                "SELECT e " +
                        "FROM Exam e " +
                        "WHERE e.id IN :ids",
                Exam.class
        );
        dataQ.setParameter("ids", ids);

        List<Exam> fetched = dataQ.getResultList();

        Map<UUID, Exam> byId = fetched.stream().collect(java.util.stream.Collectors.toMap(Exam::getId, e -> e));
        List<Exam> exams = new ArrayList<>(ids.size());
        for (UUID id : ids) {
            Exam e = byId.get(id);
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
    public Exam update(UUID id, String description, String type, String resultResponse) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        Exam existingExam = em.find(Exam.class, id);
        if (existingExam == null) {
            return null;
        }

        // Actualizar campos del examen existente
        if (description != null) {
            existingExam.setDescription(description);
        }
        if (type != null) {
            existingExam.setType(type);
        }
        if (resultResponse != null) {
            existingExam.setResultResponse(resultResponse);
        }

        return em.merge(existingExam);
    }

    @Override
    public void updateStatus(UUID id, ar.edu.itba.paw.model.ExamStatus status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("ID and status cannot be null");
        }

        Exam existingExam = em.find(Exam.class, id);
        if (existingExam != null) {
            existingExam.setStatus(status);
            em.merge(existingExam);
        }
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

    @Override
    public List<Exam> findPendingExamsByPatient(UUID patientId, int limit) {
        if (patientId == null) return List.of();
        if (limit <= 0) return List.of();

        TypedQuery<Exam> query = em.createQuery(
                "SELECT e FROM Exam e WHERE e.patient.id = :patientId AND (e.status = :s1 OR e.status = :s2) ORDER BY e.createdAt DESC",
                Exam.class
        );
        query.setParameter("patientId", patientId);
        query.setParameter("s1", ExamStatus.PENDING_PATIENT);
        query.setParameter("s2", ExamStatus.PENDING_DOCTOR);
        query.setMaxResults(limit);

        return query.getResultList();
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
