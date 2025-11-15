package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Exam;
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

import java.util.List;
import java.util.Optional;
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
    public List<Exam> findAll(UUID appointmentId, UUID patientId, String type) {
        LOGGER.info("Finding exams - appointmentId: {}, patientId: {}, type: {}", appointmentId, patientId, type);

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        List<Exam> exams = examDao.findAll(appointmentId, patientId, type);
        LOGGER.info("Found {} exams matching criteria", exams.size());
        return exams;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findAllPaginated(UUID appointmentId, UUID patientId, String type,
            int page, int pageSize, UUID medicId) {
        LOGGER.info(
                "Finding paginated exams - appointmentId: {}, patientId: {}, type: {}, medicId: {}, page: {}, pageSize: {}",
                appointmentId, patientId, type, medicId, page, pageSize);

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        if (page < PaginationConstants.MIN_PAGE) {
            LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }

        PaginatedResult<Exam> result = examDao.findAllPaginated(appointmentId, patientId, type, page, pageSize,
                medicId);
        LOGGER.info("Found {} exams", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Exam> findPendingExamsByMedic(UUID medicId, int limit) {
        LOGGER.info("Finding pending exams for medic: {} with limit: {}", medicId, limit);
        if (medicId == null) {
            LOGGER.error("Attempted to find pending exams with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        // Get all exams for this medic and filter pending ones
        // TODO: Agregar filtro en DAO para exámenes pendientes en lugar de usar paginación masiva
        var examResult = examDao.findAllPaginated(null, null, null, 1, 1000, medicId);
        List<Exam> pendingExams = examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .limit(limit)
                .toList();
        LOGGER.info("Found {} pending exams for medic: {} out of {} total exams",
                pendingExams.size(), medicId, examResult.getItems().size());
        return pendingExams;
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
    public List<Exam> findPendingExamsByPatient(UUID patientId, int limit) {
        LOGGER.info("Finding pending exams for patient: {} with limit: {}", patientId, limit);
        if (patientId == null) {
            LOGGER.error("Attempted to find pending exams with null patient ID");
            throw new InvalidParameterException("Patient ID cannot be null");
        }

        // Get all exams for this patient and filter pending ones
        // TODO: Agregar filtro en DAO para exámenes pendientes en lugar de usar paginación masiva
        var examResult = examDao.findAllPaginated(null, patientId, null, 1, 1000, null);
        List<Exam> pendingExams = examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .limit(limit)
                .toList();
        LOGGER.info("Found {} pending exams for patient: {} out of {} total exams",
                pendingExams.size(), patientId, examResult.getItems().size());
        return pendingExams;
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

        // Get all exams for this patient and count unique medics
        // TODO: Agregar método específico en DAO para contar médicos únicos en lugar de usar paginación masiva
        var examResult = examDao.findAllPaginated(null, patientId, null, 1, 1000, null);
        long uniqueMedicCount = examResult.getItems().stream()
                .map(e -> e.getMedic().getId())
                .distinct()
                .count();
        LOGGER.info("Patient {} has exams from {} unique medics (total {} exams)",
                patientId, uniqueMedicCount, examResult.getItems().size());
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
    public Exam create(final UUID patientId, UUID medicId, String description, String type, List<File> orderFiles,
            UUID appointmentId) {
        LOGGER.info("Creating exam for patient: {}, medic: {}, type: {} with {} order files, appointmentId: {}",
                patientId, medicId, type, orderFiles != null ? orderFiles.size() : 0, appointmentId);

        Exam exam = new Exam();

        if (appointmentId != null) {
            // Get the appointment to extract patient and medic info
            Optional<ar.edu.itba.paw.model.Appointment> appointmentOpt = appointmentService.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                LOGGER.error("Appointment not found with ID: {}", appointmentId);
                throw new InvalidParameterException("Appointment not found with ID: " + appointmentId.toString());
            }
            ar.edu.itba.paw.model.Appointment appointment = appointmentOpt.get();
            exam.setAppointment(appointment);
            exam.setPatient(appointment.getPatient());
            exam.setMedic(appointment.getMedic());
            LOGGER.info("Exam created from appointment: {} for patient: {} and medic: {}",
                    appointmentId, appointment.getPatient().getId(), appointment.getMedic().getId());
        } else {
            Optional<Patient> patientOpt = patientDao.findById(patientId);
            if (!patientOpt.isPresent()) {
                LOGGER.error("Patient not found with ID: {}", patientId);
                throw new PatientNotFoundException("Patient not found with ID: " + patientId);
            }
            Patient patient = patientOpt.get();

            Optional<Medic> medicOpt = medicDao.findById(medicId);
            if (!medicOpt.isPresent()) {
                LOGGER.error("Medic not found with ID: {}", medicId);
                throw new MedicNotFoundException("Medic not found with ID: " + medicId);
            }
            Medic medic = medicOpt.get();

            exam.setPatient(patient);
            exam.setMedic(medic);
            LOGGER.info("Exam created for patient: {} and medic: {}", patientId, medicId);
        }

        exam.setDescription(description);
        exam.setType(type);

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

        if (orderFiles != null) {
            for (File orderFile : orderFiles) {
                File file = fileService.create(orderFolderId, orderFile);
                if (file == null) {
                    LOGGER.error("Failed to create order file for exam creation");
                    throw new InvalidParameterException("Failed to create order file");
                }
                LOGGER.info("Added order file {} to exam", orderFile.getFilename());
            }
        }

        Exam createdExam = examDao.create(exam, orderFolderId, resultFolderId);
        LOGGER.info("Successfully created exam with ID: {} for patient: {} and medic: {}",
                createdExam.getId(), patientId, medicId);

        examDao.updateStatus(createdExam.getId(), ExamStatus.PENDING_PATIENT);

        Optional<Exam> examWithFilesOpt = examDao.findById(createdExam.getId());

        String patientEmail = null;
        String patientLocale = null;
        if (examWithFilesOpt.isPresent() && examWithFilesOpt.get().getPatient() != null
                && examWithFilesOpt.get().getPatient().getUser() != null) {
            Exam examWithFiles = examWithFilesOpt.get();
            patientEmail = examWithFiles.getPatient().getEmail();
            patientLocale = examWithFiles.getPatient().getUser().getLocale();
            LOGGER.info("EXAM SERVICE: Patient locale from DB: '{}'", patientLocale);
        } else {
            LOGGER.warn("Could not get patient locale - patient or user is null for exam: {}",
                    examWithFilesOpt.isPresent() ? examWithFilesOpt.get().getId() : "null");
        }
        if (patientEmail != null) {
            LOGGER.info("Sending exam request email to patient: {}", patientEmail);
            emailService.sendExamRequestEmail(patientEmail, examWithFilesOpt.get(), patientLocale);
        } else {
            LOGGER.warn("Could not send exam request email - patient email not available for exam: {}",
                    examWithFilesOpt.isPresent() ? examWithFilesOpt.get().getId() : "null");
        }

        return examWithFilesOpt.isPresent() ? examWithFilesOpt.get() : createdExam;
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
        Exam exam = examOpt.get();
        if (description != null) {
            exam.setDescription(description);
            LOGGER.info("Updated description for exam: {}", id);
        }
        if (type != null) {
            exam.setType(type);
            LOGGER.info("Updated type to '{}' for exam: {}", type, id);
        }
        if (resultResponse != null) {
            exam.setResultResponse(resultResponse);
            LOGGER.info("Updated result response for exam: {}", id);
        }
        Exam updatedExam = examDao.update(id, exam);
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

        // Si se actualizó el resultResponse, enviar email al paciente
        if (resultResponse != null && updatedExam != null && updatedExam.getPatient() != null
                && updatedExam.getPatient().getUser() != null) {
            String patientEmail = updatedExam.getPatient().getEmail();
            String patientLocale = updatedExam.getPatient().getUser().getLocale();
            if (patientEmail != null) {
                LOGGER.info("Sending exam comment email to patient: {} for exam: {}", patientEmail, id);
                emailService.sendExamCommentAddedEmail(patientEmail, updatedExam, patientLocale);
            } else {
                LOGGER.warn("Could not send exam comment email - patient email not available for exam: {}", id);
            }
        } else if (resultResponse != null) {
            LOGGER.warn("Could not send exam comment email - patient or user is null for exam: {}", id);
        }

        return updatedExam;
    }

    @Transactional
    @Override
    public void delete(final UUID id) {
        LOGGER.info("Deleting exam with ID: {}", id);
        examDao.delete(id);
        LOGGER.info("Successfully deleted exam with ID: {}", id);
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
        String doctorEmail = null;
        if (examOpt.isPresent() && examOpt.get().getMedic() != null && examOpt.get().getMedic().getUser() != null) {
            Exam exam = examOpt.get();
            doctorEmail = exam.getMedic().getEmail();
            String doctorLocale = exam.getMedic().getUser().getLocale();
            LOGGER.info("EXAM SERVICE: Medic locale from DB: '{}'", doctorLocale);
            if (doctorEmail != null) {
                LOGGER.info("Sending exam uploaded email to doctor: {} for exam: {}", doctorEmail, examId);
                emailService.sendExamUploadedEmail(doctorEmail, exam, doctorLocale);
            } else {
                LOGGER.warn("Could not send exam uploaded email - doctor email not available for exam: {}", examId);
            }
        } else {
            LOGGER.warn("Could not send exam uploaded email - exam, medic, or user not found for exam: {}", examId);
        }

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
