package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.Query;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class FileJpaDao implements FileDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public UUID createFolder() {
        //todo: chequear si esto esta bien o agregamos la entidad
        // Crear un folder usando SQL nativo ya que no tenemos entidad Folder
        UUID folderId = UUID.randomUUID();
        em.createNativeQuery("INSERT INTO folders (id, created_at, updated_at) VALUES (?, ?, ?)")
          .setParameter(1, folderId)
          .setParameter(2, java.time.LocalDateTime.now())
          .setParameter(3, java.time.LocalDateTime.now())
          .executeUpdate();
        return folderId;
    }

    @Override
    public Optional<File> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(File.class, id));
    }

    @Override
    public PaginatedResult<File> findByExam(final UUID examId, final FileCollectionRole role,
                                             final int page, final int pageSize) {
        final String folderCondition;
        if (role == FileCollectionRole.ORDER) {
            folderCondition = "f.folder_id = e.order_folder_id";
        } else if (role == FileCollectionRole.RESULT) {
            folderCondition = "f.folder_id = e.result_folder_id";
        } else {
            folderCondition = "(f.folder_id = e.order_folder_id OR f.folder_id = e.result_folder_id)";
        }

        final String from = " FROM folder_files f JOIN exams e ON e.id = :parentId AND " + folderCondition;
        final String order = role == null
                ? " ORDER BY CASE WHEN f.folder_id = e.order_folder_id THEN 0 ELSE 1 END, f.created_at ASC, f.id ASC"
                : " ORDER BY f.created_at ASC, f.id ASC";
        return findPage(from, order, examId, page, pageSize);
    }

    @Override
    public PaginatedResult<File> findByPrescription(final UUID prescriptionId,
                                                     final int page, final int pageSize) {
        final String from = " FROM folder_files f JOIN prescriptions p"
                + " ON p.id = :parentId AND f.folder_id = p.prescription_folder_id";
        return findPage(from, " ORDER BY f.created_at ASC, f.id ASC", prescriptionId, page, pageSize);
    }

    @Override
    public boolean examExists(final UUID examId) {
        return exists("SELECT COUNT(*) FROM exams e WHERE e.id = :id", examId);
    }

    @Override
    public boolean prescriptionExists(final UUID prescriptionId) {
        return exists("SELECT COUNT(*) FROM prescriptions p WHERE p.id = :id", prescriptionId);
    }

    @Override
    public boolean canAccessExam(final UUID examId, final AuthenticatedActor actor) {
        final String ownerColumn = actor.getRole() == AuthenticatedActor.Role.MEDIC ? "medic_id" : "patient_id";
        return exists("SELECT COUNT(*) FROM exams e WHERE e.id = :id AND e." + ownerColumn + " = :actorId",
                examId, actor.getRoleId());
    }

    @Override
    public boolean canAccessPrescription(final UUID prescriptionId, final AuthenticatedActor actor) {
        final String ownerColumn = actor.getRole() == AuthenticatedActor.Role.MEDIC ? "medic_id" : "patient_id";
        return exists("SELECT COUNT(*) FROM prescriptions p WHERE p.id = :id AND p." + ownerColumn + " = :actorId",
                prescriptionId, actor.getRoleId());
    }

    @Override
    public boolean canAccess(final UUID fileId, final AuthenticatedActor actor) {
        final String ownerColumn = actor.getRole() == AuthenticatedActor.Role.MEDIC ? "medic_id" : "patient_id";
        final String sql = "SELECT COUNT(*) FROM folder_files f WHERE f.id = :id AND ("
                + "EXISTS (SELECT 1 FROM exams e WHERE (e.order_folder_id = f.folder_id"
                + " OR e.result_folder_id = f.folder_id) AND e." + ownerColumn + " = :actorId)"
                + " OR EXISTS (SELECT 1 FROM prescriptions p WHERE p.prescription_folder_id = f.folder_id"
                + " AND p." + ownerColumn + " = :actorId))";
        return exists(sql, fileId, actor.getRoleId());
    }

    private PaginatedResult<File> findPage(final String from, final String order, final UUID parentId,
                                            final int page, final int pageSize) {
        final int safePage = PaginationConstants.safePage(page);
        final int safePageSize = PaginationConstants.safePageSize(pageSize);
        final int totalItems = ((Number) em.createNativeQuery("SELECT COUNT(*)" + from)
                .setParameter("parentId", parentId)
                .getSingleResult()).intValue();
        final int totalPages = totalItems == 0 ? 0 : (int) Math.ceil((double) totalItems / safePageSize);

        if (totalItems == 0 || safePage > totalPages) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, safePageSize, safePage, totalPages);
        }

        @SuppressWarnings("unchecked")
        final List<String> rawIds = em.createNativeQuery("SELECT CAST(f.id AS VARCHAR(36))" + from + order)
                .setParameter("parentId", parentId)
                .setFirstResult(PaginationConstants.calculateOffset(safePage, safePageSize))
                .setMaxResults(safePageSize)
                .getResultList();
        final List<UUID> ids = rawIds.stream().map(UUID::fromString).collect(Collectors.toList());
        final List<File> unordered = em.createQuery("SELECT f FROM File f WHERE f.id IN :ids", File.class)
                .setParameter("ids", ids)
                .getResultList();
        final Map<UUID, File> byId = unordered.stream().collect(Collectors.toMap(
                File::getId, file -> file, (left, right) -> left, LinkedHashMap::new));
        final List<File> ordered = ids.stream().map(byId::get).collect(Collectors.toList());
        return new PaginatedResult<>(ordered, totalItems, safePageSize, safePage, totalPages);
    }

    private boolean exists(final String sql, final UUID id) {
        return ((Number) em.createNativeQuery(sql).setParameter("id", id).getSingleResult()).longValue() > 0;
    }

    private boolean exists(final String sql, final UUID id, final UUID actorId) {
        final Query query = em.createNativeQuery(sql)
                .setParameter("id", id)
                .setParameter("actorId", actorId);
        return ((Number) query.getSingleResult()).longValue() > 0;
    }

    @Override
    public boolean existsAnyInFolder(UUID folderId) {
        if (folderId == null) {
            return false;
        }
        
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(f) FROM File f WHERE f.folderId = :folderId", Long.class);
        query.setParameter("folderId", folderId);
        return query.getSingleResult() > 0;
    }

    @Override
    public File create(UUID folderId, String filename, byte[] fileContent) {
        if (folderId == null) {
            throw new IllegalArgumentException("Folder ID cannot be null");
        }
        if (filename == null || filename.isEmpty()) {
            throw new IllegalArgumentException("Filename cannot be null or empty");
        }
        if (fileContent == null) {
            throw new IllegalArgumentException("File content cannot be null");
        }
        File file = new File(filename, fileContent);
        file.setFolderId(folderId);
        em.persist(file);
        return file;
    }

    @Override
    public boolean isStaged(final UUID id) {
        if (id == null) {
            return false;
        }
        final String sql = "SELECT COUNT(*) FROM folder_files f WHERE f.id = :id"
                + " AND NOT EXISTS (SELECT 1 FROM exams e WHERE e.order_folder_id = f.folder_id"
                + " OR e.result_folder_id = f.folder_id)"
                + " AND NOT EXISTS (SELECT 1 FROM prescriptions p"
                + " WHERE p.prescription_folder_id = f.folder_id)";
        return ((Number) em.createNativeQuery(sql)
                .setParameter("id", id)
                .getSingleResult()).longValue() > 0;
    }

    @Override
    public boolean deleteStaged(final UUID id) {
        if (!isStaged(id)) {
            return false;
        }
        final File file = em.find(File.class, id);
        if (file == null) {
            return false;
        }

        final UUID folderId = file.getFolderId();
        em.remove(file);
        em.flush();
        em.createNativeQuery("DELETE FROM folders WHERE id = :folderId"
                        + " AND NOT EXISTS (SELECT 1 FROM folder_files f WHERE f.folder_id = :folderId)"
                        + " AND NOT EXISTS (SELECT 1 FROM exams e WHERE e.order_folder_id = :folderId"
                        + " OR e.result_folder_id = :folderId)"
                        + " AND NOT EXISTS (SELECT 1 FROM prescriptions p"
                        + " WHERE p.prescription_folder_id = :folderId)")
                .setParameter("folderId", folderId)
                .executeUpdate();
        return true;
    }

    @Override
    public int deleteExpiredStaging(final LocalDateTime cutoff) {
        if (cutoff == null) {
            return 0;
        }
        final String expiredFolders = "SELECT fo.id FROM folders fo WHERE fo.created_at < :cutoff"
                + " AND NOT EXISTS (SELECT 1 FROM exams e WHERE e.order_folder_id = fo.id"
                + " OR e.result_folder_id = fo.id)"
                + " AND NOT EXISTS (SELECT 1 FROM prescriptions p"
                + " WHERE p.prescription_folder_id = fo.id)";
        em.createNativeQuery("DELETE FROM folder_files WHERE folder_id IN (" + expiredFolders + ")")
                .setParameter("cutoff", cutoff)
                .executeUpdate();
        return em.createNativeQuery("DELETE FROM folders WHERE id IN (" + expiredFolders + ")")
                .setParameter("cutoff", cutoff)
                .executeUpdate();
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            return;
        }
        File file = em.find(File.class, id);
        if (file != null) {
            em.remove(file);
        }
    }
}
