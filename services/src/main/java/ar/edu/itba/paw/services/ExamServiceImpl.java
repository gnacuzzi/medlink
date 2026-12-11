package ar.edu.itba.paw.services;

import java.util.function.Predicate;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;
import ar.edu.itba.paw.model.ResourceRevision;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamFilter;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class ExamServiceImpl implements ExamService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExamServiceImpl.class);

    private final ExamDao examDao;
    private final FileService fileService;
    private final ar.edu.itba.paw.interfaces.FileDao fileDao;
    private final EmailService emailService;
    private final AppointmentService appointmentService;
    private final PatientDao patientDao;
    private final MedicDao medicDao;

    @Autowired
    public ExamServiceImpl(final ExamDao examDao, final FileService fileService, final ar.edu.itba.paw.interfaces.FileDao fileDao,
            final EmailService emailService, final AppointmentService appointmentService, final PatientDao patientDao, 
            final MedicDao medicDao) {
        this.examDao = examDao;
        this.fileService = fileService;
        this.fileDao = fileDao;
        this.emailService = emailService;
        this.appointmentService = appointmentService;
        this.patientDao = patientDao;
        this.medicDao = medicDao;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Exam> findById(UUID id) {
        LOGGER.info("Finding exam by ID: {}", id);
        Optional<Exam> examOpt = examDao.findById(id);
        if (examOpt.isPresent()) {
            Exam exam = examOpt.get();
            LOGGER.info("Found exam with ID: {} of type: {} for patient: {}", id, exam.getType(),
                    exam.getPatient().getId());
        } else {
            LOGGER.warn("Exam not found with ID: {}", id);
        }
        return examOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Exam> findById(final UUID id, final AuthenticatedActor actor) {
        ClinicalDataAuthorization.requireActor(actor);
        final Optional<Exam> exam = findById(id);
        exam.ifPresent(value -> ClinicalDataAuthorization.requireAccess(
                value.getPatient().getId(), value.getMedic().getId(), actor));
        return exam;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findAll(final ExamFilter filter) {
        if (filter == null) {
            throw new InvalidParameterException("Exam filter cannot be null");
        }

        final ExamFilter normalizedFilter = normalizeFilter(filter);

        LOGGER.info(
                "Finding paginated exams - appointmentId: {}, patientId: {}, type: {}, medicId: {}, status: {}, page: {}, pageSize: {}",
                normalizedFilter.getAppointmentId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getType(),
                normalizedFilter.getMedicId(),
                normalizedFilter.getStatus(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize());

        PaginatedResult<Exam> result = examDao.findAll(
                normalizedFilter.getAppointmentId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getType(),
                normalizedFilter.getMedicId(),
                normalizedFilter.getStatus(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize()
        );
        LOGGER.info("Found {} exams", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findAll(final ExamFilter filter, final AuthenticatedActor actor) {
        if (filter == null) {
            throw new InvalidParameterException("Exam filter cannot be null");
        }
        final UUID patientId = ClinicalDataAuthorization.scope(
                filter.getPatientId(), actor, AuthenticatedActor.Role.PATIENT);
        final UUID medicId = ClinicalDataAuthorization.scope(
                filter.getMedicId(), actor, AuthenticatedActor.Role.MEDIC);
        return findAll(new ExamFilter(filter.getAppointmentId(), patientId, medicId, filter.getType(),
                filter.getStatus(), filter.getPage(), filter.getPageSize()));
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findAll(UUID appointmentId, UUID patientId, String type, UUID medicId,
            ExamStatus status, int page, int pageSize) {
        return findAll(new ExamFilter(appointmentId, patientId, medicId, type, status, page, pageSize));
    }

    private ExamFilter normalizeFilter(final ExamFilter filter) {
        int page = filter.getPage();
        int pageSize = filter.getPageSize();

        if (page < PaginationConstants.MIN_PAGE) {
            LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }

        return filter.withPagination(page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingExamsByMedic(UUID medicId) {
        LOGGER.info("Counting pending exams for medic: {}", medicId);
        if (medicId == null) {
            LOGGER.error("Attempted to count pending exams with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        return examDao.countPendingExamsByMedic(medicId);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findPendingExamsByPatient(UUID patientId, int page, int pageSize) {
        LOGGER.info("Finding pending exams for patient: {}, page: {}, pageSize: {}", patientId, page, pageSize);
        if (patientId == null) {
            LOGGER.error("Attempted to find pending exams with null patient ID");
            throw new InvalidParameterException("Patient ID cannot be null");
        }

        page = PaginationConstants.safePage(page);
        pageSize = PaginationConstants.safePageSize(pageSize);

        // Use status filter to get pending patient exams efficiently
        PaginatedResult<Exam> result = examDao.findAll(null, patientId, null, null, ExamStatus.PENDING_PATIENT, page, pageSize);
        LOGGER.info("Found {} pending exams for patient: {} (page {} of {}, total: {})", 
                result.getItems().size(), patientId, result.getCurrentPage(), result.getTotalPages(), result.getTotalItems());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingExamsByPatient(UUID patientId) {
        LOGGER.info("Counting pending exams for patient: {}", patientId);
        if (patientId == null) {
            LOGGER.error("Attempted to count pending exams with null patient ID");
            throw new InvalidParameterException("Patient ID cannot be null");
        }

        return examDao.countPendingExamsByPatient(patientId);
    }

    @Transactional(readOnly = true)
    @Override
    public long countUniqueMedicsByPatient(UUID patientId) {
        LOGGER.info("Counting unique medics for patient: {}", patientId);
        if (patientId == null) {
            LOGGER.error("Attempted to count unique medics with null patient ID");
            throw new InvalidParameterException("Patient ID cannot be null");
        }

        long uniqueMedicCount = examDao.countUniqueMedicsByPatient(patientId);
        LOGGER.info("Patient {} has exams from {} unique medics", patientId, uniqueMedicCount);
        return uniqueMedicCount;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findPendingObservationsExamsByMedic(UUID medicId, int page, int pageSize) {
        LOGGER.info("Finding exams with results but no observations for medic: {}, page: {}, pageSize: {}", 
                medicId, page, pageSize);
        
        if (medicId == null) {
            LOGGER.error("Attempted to find exams with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        page = PaginationConstants.safePage(page);
        pageSize = PaginationConstants.safePageSize(pageSize);

        PaginatedResult<Exam> result = examDao.findPendingObservationsExamsByMedic(medicId, page, pageSize);
        LOGGER.info("Found {} exams with results but no observations for medic: {}", 
                result.getItems().size(), medicId);
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingObservationsExamsByMedic(UUID medicId) {
        LOGGER.info("Counting exams with results but no observations for medic: {}", medicId);
        
        if (medicId == null) {
            LOGGER.error("Attempted to count exams with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        return examDao.countPendingObservationsExamsByMedic(medicId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasExamWithMedic(UUID patientId, String medicEmail) {
        if (patientId == null || medicEmail == null || medicEmail.isBlank()) {
            LOGGER.warn("Invalid parameters when checking exam access to patient {}", patientId);
            return false;
        }
        boolean hasHistory = examDao.hasExamBetweenMedicAndPatient(patientId, medicEmail);
        LOGGER.debug("Patient {} has exam history with medic {}: {}", patientId, medicEmail, hasHistory);
        return hasHistory;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByPatientUsername(UUID examId, String username) {
        if (examId == null || username == null) {
            throw new InvalidParameterException("Exam ID and username cannot be null");
        }

        Optional<Exam> examOpt = examDao.findById(examId);
        if (!examOpt.isPresent() || examOpt.get().getPatient() == null || examOpt.get().getPatient().getEmail() == null) {
            return false;
        }

        return examOpt.get().getPatient().getEmail().equalsIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByMedicUsername(UUID examId, String username) {
        if (examId == null || username == null) {
            throw new InvalidParameterException("Exam ID and username cannot be null");
        }

        Optional<Exam> examOpt = examDao.findById(examId);
        if (!examOpt.isPresent() || examOpt.get().getMedic() == null || examOpt.get().getMedic().getEmail() == null) {
            return false;
        }

        return examOpt.get().getMedic().getEmail().equalsIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isFileOwnedByPatientUsername(UUID fileId, String username) {
        if (fileId == null || username == null) {
            throw new InvalidParameterException("File ID and username cannot be null");
        }

        return examDao.isFileOwnedByPatientUsername(fileId, username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isFileOwnedByMedicUsername(UUID fileId, String username) {
        if (fileId == null || username == null) {
            throw new InvalidParameterException("File ID and username cannot be null");
        }

        return examDao.isFileOwnedByMedicUsername(fileId, username);
    }

    @Transactional
    @Override
    public Exam create(final CreateExamCommand command, final AuthenticatedActor actor) {
        if (command == null) {
            throw new InvalidParameterException("Exam command is required");
        }
        requireRole(actor, AuthenticatedActor.Role.MEDIC);

        final UUID actorMedicId = actor.getRoleId();
        medicDao.findById(actorMedicId)
                .orElseThrow(() -> new MedicNotFoundException("Medic not found with ID: " + actorMedicId));
        if (command.getMedicId() != null && !actorMedicId.equals(command.getMedicId())) {
            throw new ForbiddenOperationException("A medic cannot create an exam on behalf of another medic");
        }
        if (command.getDescription() == null || command.getDescription().trim().isEmpty()) {
            throw new InvalidParameterException("Description is required");
        }
        if (command.getType() == null || command.getType().trim().isEmpty()) {
            throw new InvalidParameterException("Exam type is required");
        }

        final UUID effectivePatientId;
        if (command.getAppointmentId() != null) {
            final ar.edu.itba.paw.model.Appointment appointment = appointmentService
                    .findById(command.getAppointmentId())
                    .orElseThrow(() -> new AppointmentNotFoundException(
                            "Appointment not found with ID: " + command.getAppointmentId()));
            if (appointment.getMedic() == null || !actorMedicId.equals(appointment.getMedic().getId())) {
                throw new ForbiddenOperationException("The appointment does not belong to the authenticated medic");
            }
            if (appointment.getPatient() == null || appointment.getPatient().getId() == null) {
                throw new DataInconsistencyException("Appointment has no patient");
            }
            effectivePatientId = appointment.getPatient().getId();
            if (command.getPatientId() != null && !effectivePatientId.equals(command.getPatientId())) {
                throw new ConflictException("Patient does not match appointment");
            }
        } else {
            if (command.getPatientId() == null) {
                throw new InvalidParameterException("Patient id is required");
            }
            effectivePatientId = patientDao.findById(command.getPatientId())
                    .orElseThrow(() -> new PatientNotFoundException(
                            "Patient not found with ID: " + command.getPatientId()))
                    .getId();
        }

        final List<File> orderFiles = resolveCommandFiles(command.getOrderFileIds());
        final Exam created = create(
                effectivePatientId,
                actorMedicId,
                command.getDescription().trim(),
                command.getType().trim(),
                orderFiles,
                command.getAppointmentId()
        );
        fileService.discardStagedFiles(command.getOrderFileIds());
        return created;
    }

    @Transactional
    @Override
    public Exam update(final UpdateExamCommand command, final AuthenticatedActor actor,
            final Predicate<Exam> versionMatches) {
        if (command == null || command.getExamId() == null) {
            throw new InvalidParameterException("Exam id is required");
        }
        if (actor == null) {
            throw new ForbiddenOperationException();
        }
        if (command.getRequestedStatus() == null
                && command.getResultFileIds() == null
                && command.getResultComment() == null) {
            throw new InvalidParameterException("At least one update field is required");
        }

        final Exam existing = examDao.findByIdForUpdate(command.getExamId())
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + command.getExamId()));

        final UUID ownerId = switch (actor.getRole()) {
            case PATIENT -> existing.getPatient() == null ? null : existing.getPatient().getId();
            case MEDIC -> existing.getMedic() == null ? null : existing.getMedic().getId();
        };
        requireOwner(ownerId, actor.getRoleId());
        if (!versionMatches.test(existing)) {
            throw new StaleResourceException();
        }

        if (actor.getRole() == AuthenticatedActor.Role.PATIENT) {
            if (command.getResultComment() != null || command.getRequestedStatus() != null) {
                throw new ForbiddenOperationException("Patients may only update result files");
            }
            if (existing.getStatus() != ExamStatus.PENDING_PATIENT) {
                throw new ConflictException("Result files can only be uploaded while the exam is pending patient action");
            }
            syncResultFiles(existing, command.getResultFileIds());
        } else {
            if (command.getResultFileIds() != null) {
                throw new ForbiddenOperationException("Medics may not update result files");
            }
            if (existing.getStatus() != ExamStatus.PENDING_DOCTOR
                    && existing.getStatus() != ExamStatus.COMPLETED) {
                throw new ConflictException("Comments can only be updated after result files are available");
            }
            updateResultComment(existing, command);
        }

        existing.setUpdatedAt(ResourceRevision.next(existing.getUpdatedAt()));
        examDao.refreshAfterUpdate(existing);
        return existing;
    }

    private List<File> resolveCommandFiles(final List<UUID> fileIds) {
        final List<File> files = new ArrayList<>();
        for (final UUID fileId : fileIds) {
            if (fileId == null) {
                throw new InvalidParameterException("Invalid file id");
            }
            final File file = fileService.findById(fileId)
                    .orElseThrow(() -> new FileNotFoundException("File not found with id: " + fileId));
            files.add(new File(file.getFilename(), file.getFile()));
        }
        return files;
    }

    private void syncResultFiles(final Exam exam, final List<UUID> desiredFileIds) {
        if (desiredFileIds == null) {
            return;
        }
        if (desiredFileIds.stream().anyMatch(java.util.Objects::isNull)) {
            throw new InvalidParameterException("Invalid file id");
        }

        final Set<UUID> desiredIds = new LinkedHashSet<>(desiredFileIds);
        final List<File> existingFiles = exam.getResultFiles() == null
                ? Collections.emptyList()
                : exam.getResultFiles();
        final Set<UUID> existingIds = new LinkedHashSet<>();
        for (final File existingFile : existingFiles) {
            existingIds.add(existingFile.getId());
            if (!desiredIds.contains(existingFile.getId())) {
                fileService.delete(existingFile.getId());
            }
        }

        final List<File> additions = new ArrayList<>();
        final List<UUID> consumedStagedIds = new ArrayList<>();
        for (final UUID desiredId : desiredIds) {
            if (!existingIds.contains(desiredId)) {
                final File staged = fileService.findById(desiredId)
                        .orElseThrow(() -> new FileNotFoundException("File not found with id: " + desiredId));
                additions.add(new File(staged.getFilename(), staged.getFile()));
                consumedStagedIds.add(desiredId);
            }
        }

        if (!additions.isEmpty()) {
            if (exam.getResultFolderId() == null) {
                throw new DataInconsistencyException("Exam has no result folder");
            }
            fileService.create(exam.getResultFolderId(), additions);
            fileService.discardStagedFiles(consumedStagedIds);
        }

        examDao.updateStatus(exam.getId(), desiredIds.isEmpty()
                ? ExamStatus.PENDING_PATIENT
                : ExamStatus.PENDING_DOCTOR);

        if (!additions.isEmpty()) {
            final Exam updated = examDao.findById(exam.getId()).orElse(exam);
            if (updated.getMedic() != null && updated.getMedic().getUser() != null
                    && updated.getMedic().getEmail() != null) {
                sendEmailAfterCommit(updated, () -> emailService.sendExamUploadedEmail(
                        updated.getMedic().getEmail(), updated, updated.getMedic().getUser().getLocale()));
            }
        }
    }

    private void updateResultComment(final Exam existing, final UpdateExamCommand command) {
        final String comment = command.getResultComment() == null
                ? existing.getResultResponse()
                : command.getResultComment().trim();
        final boolean hasFiles = existing.getResultFolderId() != null
                && fileDao.existsAnyInFolder(existing.getResultFolderId());
        if (!hasFiles) {
            throw new DataInconsistencyException("Exam status indicates results but the result folder is empty");
        }
        final ExamStatus resultingStatus = comment == null || comment.isEmpty()
                ? ExamStatus.PENDING_DOCTOR
                : ExamStatus.COMPLETED;

        if (command.getRequestedStatus() != null && command.getRequestedStatus() != resultingStatus) {
            throw new ConflictException("Requested status is inconsistent with exam files and comment");
        }
        if (command.getResultComment() != null) {
            examDao.update(existing.getId(), existing.getDescription(), existing.getType(), comment);
        }
        examDao.updateStatus(existing.getId(), resultingStatus);

        if (command.getResultComment() != null && !comment.isEmpty()) {
            final Exam updated = examDao.findById(existing.getId()).orElse(existing);
            if (updated.getPatient() != null && updated.getPatient().getUser() != null
                    && updated.getPatient().getEmail() != null) {
                sendEmailAfterCommit(updated, () -> emailService.sendExamCommentAddedEmail(
                        updated.getPatient().getEmail(), updated, updated.getPatient().getUser().getLocale()));
            }
        }
    }

    private void requireRole(final AuthenticatedActor actor, final AuthenticatedActor.Role role) {
        if (actor == null || actor.getRole() != role) {
            throw new ForbiddenOperationException();
        }
    }

    private void requireOwner(final UUID ownerId, final UUID actorId) {
        if (ownerId == null || !ownerId.equals(actorId)) {
            throw new ForbiddenOperationException("The exam does not belong to the authenticated actor");
        }
    }

    @Transactional
    @Override
    public Exam create(UUID patientId, UUID medicId, String description, String type, List<File> orderFiles,
            UUID appointmentId) {
        LOGGER.info("Creating exam for patient: {}, medic: {}, type: {} with {} order files, appointmentId: {}",
                patientId, medicId, type, orderFiles != null ? orderFiles.size() : 0, appointmentId);

        final UUID finalPatientId;
        final UUID finalMedicId;
        
        if (appointmentId != null) {
            // Get the appointment to extract patient and medic info
            Optional<ar.edu.itba.paw.model.Appointment> appointmentOpt = appointmentService.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                LOGGER.error("Appointment not found with ID: {}", appointmentId);
                throw new InvalidParameterException("Appointment not found with ID: " + appointmentId.toString());
            }
            ar.edu.itba.paw.model.Appointment appointment = appointmentOpt.get();
            finalPatientId = appointment.getPatient().getId();
            finalMedicId = appointment.getMedic().getId();
            LOGGER.info("Exam created from appointment: {} for patient: {} and medic: {}",
                    appointmentId, finalPatientId, finalMedicId);
        } else {
            Optional<Patient> patientOpt = patientDao.findById(patientId);
            if (!patientOpt.isPresent()) {
                LOGGER.error("Patient not found with ID: {}", patientId);
                throw new PatientNotFoundException("Patient not found with ID: " + patientId);
            }

            Optional<Medic> medicOpt = medicDao.findById(medicId);
            if (!medicOpt.isPresent()) {
                LOGGER.error("Medic not found with ID: {}", medicId);
                throw new MedicNotFoundException("Medic not found with ID: " + medicId);
            }
            
            finalPatientId = patientId;
            finalMedicId = medicId;
            LOGGER.info("Exam created for patient: {} and medic: {}", finalPatientId, finalMedicId);
        }

        UUID orderFolderId = fileService.createFolder();
        if (orderFolderId == null) {
            LOGGER.error("Failed to create order folder for exam creation");
            throw new InvalidParameterException("Failed to create order folder");
        }
        LOGGER.info("Created order folder with ID: {} for exam", orderFolderId);

        UUID resultFolderId = fileService.createFolder();
        if (resultFolderId == null) {
            LOGGER.error("Failed to create result folder for exam creation");
            throw new InvalidParameterException("Failed to create result folder");
        }
        LOGGER.info("Created result folder with ID: {} for exam", resultFolderId);

        final List<File> savedOrderFiles = new ArrayList<>();
        if (orderFiles != null) {
            for (File orderFile : orderFiles) {
                File file = fileService.create(orderFolderId, orderFile.getFilename(), orderFile.getFile());
                if (file == null) {
                    LOGGER.error("Failed to create order file for exam creation");
                    throw new InvalidParameterException("Failed to create order file");
                }
                savedOrderFiles.add(file);
                LOGGER.info("Added order file {} to exam", orderFile.getFilename());
            }
        }

        Exam createdExam = examDao.create(finalPatientId, finalMedicId, appointmentId, 
                                          description, type, orderFolderId, resultFolderId);
        LOGGER.info("Successfully created exam with ID: {} for patient: {} and medic: {}",
                createdExam.getId(), finalPatientId, finalMedicId);

        examDao.updateStatus(createdExam.getId(), ExamStatus.PENDING_PATIENT);

        final Exam savedExam = examDao.findById(createdExam.getId()).orElse(null);
        if (savedExam != null && savedExam.getPatient() != null
                && savedExam.getPatient().getUser() != null && savedExam.getPatient().getEmail() != null) {
            final String patientEmail = savedExam.getPatient().getEmail();
            final String patientLocale = savedExam.getPatient().getUser().getLocale();
            sendEmailAfterCommit(savedExam,
                    () -> emailService.sendExamRequestEmail(patientEmail, savedExam, savedOrderFiles, patientLocale));
        } else {
            LOGGER.warn("Could not send exam request email - patient email not available for exam: {}", createdExam.getId());
        }

        return savedExam != null ? savedExam : createdExam;
    }

    @Transactional
    @Override
    public Exam update(UUID id, String description, String type, String resultResponse) {
        LOGGER.info("Updating exam with ID: {}, description: {}, type: {}, resultResponse provided: {}",
                id, description != null, type != null, resultResponse != null);
        Optional<Exam> examOpt = examDao.findById(id);
        if (!examOpt.isPresent()) {
            LOGGER.error("Exam not found with id: {}", id);
            throw new ExamNotFoundException("Exam not found with id: " + id.toString());
        }
        if (description != null) {
            LOGGER.info("Updated description for exam: {}", id);
        }
        if (type != null) {
            LOGGER.info("Updated type to '{}' for exam: {}", type, id);
        }
        if (resultResponse != null) {
            LOGGER.info("Updated result response for exam: {}", id);
        }
        Exam updatedExam = examDao.update(id, description, type, resultResponse);
        LOGGER.info("Successfully updated exam with ID: {}", id);

        if (resultResponse != null) {
            UUID resultFolderId = updatedExam.getResultFolderId();
            boolean hasResultFiles = resultFolderId != null && fileDao.existsAnyInFolder(resultFolderId);
            boolean hasObservations = resultResponse != null && !resultResponse.trim().isEmpty();

            if (hasResultFiles && hasObservations) {
                examDao.updateStatus(id, ExamStatus.COMPLETED);
            } else if (hasResultFiles && !hasObservations) {
                examDao.updateStatus(id, ExamStatus.PENDING_DOCTOR);
            }
        }

        // Si se actualizó el resultResponse (a un valor no vacío), enviar email al paciente
        final boolean commentAdded = resultResponse != null && !resultResponse.trim().isEmpty();
        if (commentAdded && updatedExam != null && updatedExam.getPatient() != null
                && updatedExam.getPatient().getUser() != null) {
            String patientEmail = updatedExam.getPatient().getEmail();
            String patientLocale = updatedExam.getPatient().getUser().getLocale();
            if (patientEmail != null) {
                sendEmailAfterCommit(updatedExam,
                        () -> emailService.sendExamCommentAddedEmail(patientEmail, updatedExam, patientLocale));
            } else {
                LOGGER.warn("Could not send exam comment email - patient email not available for exam: {}", id);
            }
        } else if (commentAdded) {
            LOGGER.warn("Could not send exam comment email - patient or user is null for exam: {}", id);
        }

        return updatedExam;
    }

    @Transactional
    @Override
    public void addResultFiles(UUID examId, List<File> resultFiles) {
        LOGGER.info("Adding {} result files to exam: {}", resultFiles != null ? resultFiles.size() : 0, examId);
        final UUID folderId = examDao.getResultsFolderId(examId);
        if (folderId == null) {
            LOGGER.error("Exam not found with id: {}", examId);
            throw new ExamNotFoundException("Exam not found with id: " + examId.toString());
        }
        LOGGER.info("Using results folder ID: {} for exam: {}", folderId, examId);
        fileService.create(folderId, resultFiles);
        LOGGER.info("Successfully added result files to exam: {}", examId);

        examDao.updateStatus(examId, ExamStatus.PENDING_DOCTOR);

        Optional<Exam> examOpt = examDao.findById(examId);
        if (examOpt.isPresent() && examOpt.get().getMedic() != null && examOpt.get().getMedic().getUser() != null) {
            Exam exam = examOpt.get();
            final String doctorEmail = exam.getMedic().getEmail();
            String doctorLocale = exam.getMedic().getUser().getLocale();
            LOGGER.info("EXAM SERVICE: Medic locale from DB: '{}'", doctorLocale);
            if (doctorEmail != null) {
                sendEmailAfterCommit(exam, () -> emailService.sendExamUploadedEmail(doctorEmail, exam, doctorLocale));
            } else {
                LOGGER.warn("Could not send exam uploaded email - doctor email not available for exam: {}", examId);
            }
        } else {
            LOGGER.warn("Could not send exam uploaded email - exam, medic, or user not found for exam: {}", examId);
        }

    }

    private void sendEmailAfterCommit(final Exam exam, final Runnable sendEmail) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sendEmail.run();
            return;
        }

        // The async templates use both participants' names outside this transaction.
        if (exam.getPatient() != null) {
            exam.getPatient().getFirstName();
        }
        if (exam.getMedic() != null) {
            exam.getMedic().getFirstName();
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    sendEmail.run();
                } catch (RuntimeException exception) {
                    LOGGER.error("Could not dispatch email for committed exam {}", exam.getId(), exception);
                }
            }
        });
    }

    @Transactional
    @Override
    public void removeResultFile(UUID examId, UUID fileId) {
        LOGGER.info("Removing result file: {} from exam: {}", fileId, examId);
        Optional<File> fileOpt = fileService.findById(fileId);
        if (!fileOpt.isPresent()) {
            LOGGER.error("File not found with id: {}", fileId);
            throw new FileNotFoundException("File not found with id: " + fileId.toString());
        }
        File file = fileOpt.get();
        UUID folderId = file.getFolderId();
        if (folderId == null) {
            LOGGER.error("Folder id not found with file id: {}", fileId);
            throw new InvalidParameterException("Folder id not found with file id: " + fileId.toString());
        }
        if (!folderId.equals(examDao.getResultsFolderId(examId))) {
            LOGGER.error("Trying to remove file from wrong exam: {}", examId);
            throw new InvalidParameterException("Trying to remove file from wrong exam: " + examId.toString());
        }
        fileService.delete(fileId);
        LOGGER.info("Successfully removed result file: {} from exam: {}", fileId, examId);

        UUID resultFolderId = examDao.getResultsFolderId(examId);
        boolean hasResultFiles = resultFolderId != null && fileDao.existsAnyInFolder(resultFolderId);
        if (!hasResultFiles) {
            examDao.updateStatus(examId, ExamStatus.PENDING_PATIENT);
        }
    }

}
