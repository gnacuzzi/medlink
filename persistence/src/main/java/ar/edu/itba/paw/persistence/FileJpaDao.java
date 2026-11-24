package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.model.File;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
    public List<File> findByFolderId(UUID folderId) {
        if (folderId == null) {
            return List.of();
        }
        
        TypedQuery<File> query = em.createQuery(
            "SELECT f FROM File f WHERE f.folderId = :folderId ORDER BY f.createdAt ASC", File.class);
        query.setParameter("folderId", folderId);
        return query.getResultList();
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
