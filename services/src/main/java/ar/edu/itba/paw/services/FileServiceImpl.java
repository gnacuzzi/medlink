package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.FileUploadPolicy;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.FileNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.PrescriptionNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

@Service
public class FileServiceImpl implements FileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileServiceImpl.class);
    private static final long STAGING_TTL_HOURS = 24;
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

    @Transactional(readOnly = true)
    @Override
    public Optional<File> findById(final UUID id, final AuthenticatedActor actor) {
        validateActor(actor);
        if (id == null || !fileDao.canAccess(id, actor)) {
            return Optional.empty();
        }
        return fileDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<File> findByExam(final UUID examId, final FileCollectionRole role,
                                             final int page, final int pageSize,
                                             final AuthenticatedActor actor) {
        validateActor(actor);
        if (examId == null) {
            throw new InvalidParameterException("Exam id is required");
        }
        if (!fileDao.examExists(examId)) {
            throw new ExamNotFoundException();
        }
        if (!fileDao.canAccessExam(examId, actor)) {
            throw new ForbiddenOperationException("The actor cannot access this exam's files");
        }
        return fileDao.findByExam(examId, role, page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<File> findByPrescription(final UUID prescriptionId,
                                                     final int page, final int pageSize,
                                                     final AuthenticatedActor actor) {
        validateActor(actor);
        if (prescriptionId == null) {
            throw new InvalidParameterException("Prescription id is required");
        }
        if (!fileDao.prescriptionExists(prescriptionId)) {
            throw new PrescriptionNotFoundException();
        }
        if (!fileDao.canAccessPrescription(prescriptionId, actor)) {
            throw new ForbiddenOperationException("The actor cannot access this prescription's files");
        }
        return fileDao.findByPrescription(prescriptionId, page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canAccess(final UUID id, final AuthenticatedActor actor) {
        return id != null && actor != null && fileDao.canAccess(id, actor);
    }

    @Transactional
    @Override
    public File createStagedFile(final String filename, final byte[] fileContent) {
        final String safeFilename = FileUploadPolicy.validateAndSanitize(filename, fileContent);
        final UUID folderId = fileDao.createFolder();
        if (folderId == null) {
            throw new InvalidParameterException("Failed to create staging folder");
        }
        return fileDao.create(folderId, safeFilename, fileContent);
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

        final String safeFilename = FileUploadPolicy.validateAndSanitize(filename, fileContent);
        File createdFile = fileDao.create(folderId, safeFilename, fileContent);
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
    public void discardStagedFiles(final List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        if (ids.stream().anyMatch(java.util.Objects::isNull)) {
            throw new InvalidParameterException("Invalid staged file id");
        }

        final Set<UUID> uniqueIds = new LinkedHashSet<>(ids);
        if (uniqueIds.size() != ids.size()) {
            throw new InvalidParameterException("A staged file cannot be attached more than once");
        }

        for (final UUID id : uniqueIds) {
            if (!fileDao.isStaged(id)) {
                throw new FileNotFoundException("Staged file not found with id: " + id);
            }
        }
        for (final UUID id : uniqueIds) {
            if (!fileDao.deleteStaged(id)) {
                throw new FileNotFoundException("Staged file could not be consumed: " + id);
            }
        }
    }

    @Scheduled(fixedDelayString = "${staging.cleanup.delay-ms:3600000}")
    @Transactional
    @Override
    public int cleanupExpiredStaging() {
        final LocalDateTime cutoff = LocalDateTime.now().minusHours(STAGING_TTL_HOURS);
        final int deletedFolders = fileDao.deleteExpiredStaging(cutoff);
        if (deletedFolders > 0) {
            LOGGER.info("Deleted {} expired staging folders", deletedFolders);
        }
        return deletedFolders;
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        LOGGER.info("Deleting file with ID: {}", id);
        fileDao.delete(id);
        LOGGER.info("Successfully deleted file with ID: {}", id);
    }

    private void validateActor(final AuthenticatedActor actor) {
        if (actor == null) {
            throw new ForbiddenOperationException();
        }
    }

}
