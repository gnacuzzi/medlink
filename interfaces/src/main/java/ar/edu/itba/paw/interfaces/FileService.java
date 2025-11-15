package ar.edu.itba.paw.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ar.edu.itba.paw.model.File;

public interface FileService {

    UUID createFolder();

    Optional<File> findById(UUID id);

    File create(UUID folderId, String filename, byte[] fileContent);

    List<File> create(UUID folderId, List<File> files);

    void delete(UUID id);
}
