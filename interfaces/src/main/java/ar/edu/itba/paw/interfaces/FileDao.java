package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FileDao {
    UUID createFolder();

    Optional<File> findById(UUID id);

    List<File> findByFolderId(UUID folderId);

    boolean existsAnyInFolder(UUID folderId);

    File create(File file);

    void delete(UUID id);
}
