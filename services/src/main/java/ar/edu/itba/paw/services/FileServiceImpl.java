package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileServiceImpl implements FileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileServiceImpl.class);


    private final FileDao fileDao;

    @Autowired
    public FileServiceImpl(final FileDao fileDao) {
        this.fileDao = fileDao;
    }

    @Transactional
    @Override
    public UUID createFolder() {
        LOGGER.info("Creating new folder");
        UUID folderId = fileDao.createFolder();
        if (folderId != null) {
            LOGGER.info("Successfully created folder with ID: {}", folderId);
        } else {
            LOGGER.warn("Failed to create folder - returned null ID");
        }
        return folderId;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<File> findById(UUID id) {
        LOGGER.info("Finding file by ID: {}", id);
        Optional<File> fileOpt = fileDao.findById(id);
        if (fileOpt.isPresent()) {
            File file = fileOpt.get();
            LOGGER.info("Found file with ID: {}, filename: {}, size: {} bytes", 
                       id, file.getFilename(), file.getFile() != null ? file.getFile().length : 0);
        } else {
            LOGGER.warn("File not found with ID: {}", id);
        }
        return fileOpt;
    }

    @Transactional
    @Override
    public File create(UUID folderId, String filename, byte[] fileContent) {
        LOGGER.info("Creating file in folder: {}, filename: {}, size: {} bytes", 
                   folderId, filename, fileContent != null ? fileContent.length : 0);
        if (folderId == null) {
            LOGGER.error("Attempted to create file with null folder ID");
            throw new InvalidParameterException("Folder id is required");
        }

        if (filename == null || filename.isEmpty()) {
            LOGGER.error("Attempted to create file with null or empty filename");
            throw new InvalidParameterException("Filename is required");
        }

        if (fileContent == null) {
            LOGGER.error("Attempted to create file with null file content");
            throw new InvalidParameterException("File is required");
        }

        File createdFile = fileDao.create(folderId, filename, fileContent);
        if (createdFile != null) {
            LOGGER.info("Successfully created file with ID: {} in folder: {}", createdFile.getId(), folderId);
        } else {
            LOGGER.warn("File creation returned null for filename: {} in folder: {}", filename, folderId);
        }
        return createdFile;
    }

    @Transactional
    @Override
    public List<File> create(UUID folderId, List<File> files) {
        LOGGER.info("Creating {} files in folder: {}", files != null ? files.size() : 0, folderId);
        if (files == null) {
            return new ArrayList<>();
        }
        List<File> createdFiles = files.stream()
                .map(file -> create(folderId, file.getFilename(), file.getFile()))
                .collect(Collectors.toList());
        long successfulCreations = createdFiles.stream().filter(f -> f != null).count();
        LOGGER.info("Successfully created {} out of {} files in folder: {}", 
                   successfulCreations, files.size(), folderId);
        return createdFiles;
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        LOGGER.info("Deleting file with ID: {}", id);
        fileDao.delete(id);
        LOGGER.info("Successfully deleted file with ID: {}", id);
    }
}
