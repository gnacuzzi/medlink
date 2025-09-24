package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;

import java.util.UUID;

public interface FileDao {
    UUID createFolder();

    File findById(UUID id);

    File create(File file);

    void delete(UUID id);
}
