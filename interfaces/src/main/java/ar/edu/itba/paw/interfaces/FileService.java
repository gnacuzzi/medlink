package ar.edu.itba.paw.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;

public interface FileService {

    int MAX_UPLOAD_SIZE_BYTES = FileUploadPolicy.MAX_UPLOAD_SIZE_BYTES;

    UUID createFolder();

    Optional<File> findById(UUID id);

    Optional<File> findById(UUID id, AuthenticatedActor actor);

    PaginatedResult<File> findByExam(UUID examId, FileCollectionRole role, int page, int pageSize,
                                      AuthenticatedActor actor);

    PaginatedResult<File> findByPrescription(UUID prescriptionId, int page, int pageSize,
                                              AuthenticatedActor actor);

    boolean canAccess(UUID id, AuthenticatedActor actor);

    File createStagedFile(String filename, byte[] fileContent);

    File create(UUID folderId, String filename, byte[] fileContent);

    List<File> create(UUID folderId, List<File> files);

    void discardStagedFiles(List<UUID> ids);

    int cleanupExpiredStaging();

    void delete(UUID id);
}
