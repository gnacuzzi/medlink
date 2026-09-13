package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.PrescriptionNotFoundException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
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

@Service
public class FileServiceImpl implements FileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileServiceImpl.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png", "doc", "docx");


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
        final String safeFilename = validateAndSanitizeUpload(filename, fileContent);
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

    private void validateActor(final AuthenticatedActor actor) {
        if (actor == null) {
            throw new ForbiddenOperationException();
        }
    }

    private String validateAndSanitizeUpload(final String filename, final byte[] content) {
        if (filename == null) {
            throw new InvalidParameterException("Filename is required");
        }

        String sanitized = filename.replace('\\', '/');
        sanitized = sanitized.substring(sanitized.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "")
                .replace('"', '_')
                .trim();
        if (sanitized.isEmpty() || ".".equals(sanitized) || "..".equals(sanitized)) {
            throw new InvalidParameterException("Filename is required");
        }
        if (sanitized.length() > 255) {
            throw new InvalidParameterException("Filename is too long");
        }
        if (content == null || content.length == 0) {
            throw new InvalidParameterException("File is required");
        }
        if (content.length > MAX_UPLOAD_SIZE_BYTES) {
            throw new InvalidParameterException("File exceeds the 5 MB size limit");
        }

        final int dot = sanitized.lastIndexOf('.');
        final String extension = dot < 0 ? "" : sanitized.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension) || !contentMatchesExtension(extension, content)) {
            throw new InvalidParameterException("Unsupported file type or content");
        }
        return sanitized;
    }

    private boolean contentMatchesExtension(final String extension, final byte[] content) {
        switch (extension) {
            case "pdf":
                return startsWith(content, new byte[]{'%', 'P', 'D', 'F', '-'});
            case "jpg":
            case "jpeg":
                return startsWith(content, new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff});
            case "png":
                return startsWith(content, new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a});
            case "doc":
                return startsWith(content, new byte[]{(byte) 0xd0, (byte) 0xcf, 0x11, (byte) 0xe0,
                        (byte) 0xa1, (byte) 0xb1, 0x1a, (byte) 0xe1});
            case "docx":
                return content.length >= 4 && content[0] == 'P' && content[1] == 'K'
                        && ((content[2] == 3 && content[3] == 4)
                        || (content[2] == 5 && content[3] == 6)
                        || (content[2] == 7 && content[3] == 8));
            default:
                return false;
        }
    }

    private boolean startsWith(final byte[] content, final byte[] signature) {
        return content.length >= signature.length
                && Arrays.equals(Arrays.copyOf(content, signature.length), signature);
    }
}
