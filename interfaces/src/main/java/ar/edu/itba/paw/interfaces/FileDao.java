package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FileDao {
    UUID createFolder();

    Optional<File> findById(UUID id);

    PaginatedResult<File> findByExam(UUID examId, FileCollectionRole role, int page, int pageSize);

    PaginatedResult<File> findByPrescription(UUID prescriptionId, int page, int pageSize);

    boolean examExists(UUID examId);

    boolean prescriptionExists(UUID prescriptionId);

    boolean canAccessExam(UUID examId, AuthenticatedActor actor);

    boolean canAccessPrescription(UUID prescriptionId, AuthenticatedActor actor);

    boolean canAccess(UUID fileId, AuthenticatedActor actor);

    List<File> findByFolderId(UUID folderId);

    boolean existsAnyInFolder(UUID folderId);

    File create(UUID folderId, String filename, byte[] fileContent);

    void delete(UUID id);
}
