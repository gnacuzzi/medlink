package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;
import ar.edu.itba.paw.model.exceptions.FileNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionServiceImpl.class);

    private final PrescriptionDao prescriptionDao;

    private final FileService fileService;

    private final EmailService emailService;

    private final AppointmentService appointmentService;

    private final PatientDao patientDao;

    private final MedicDao medicDao;

    private final ExamDao examDao;

    @Autowired
    public PrescriptionServiceImpl(PrescriptionDao prescriptionDao, FileService fileService, EmailService emailService,
                                   AppointmentService appointmentService, PatientDao patientDao, MedicDao medicDao,
                                   ExamDao examDao) {
        this.prescriptionDao = prescriptionDao;
        this.fileService = fileService;
        this.emailService = emailService;
        this.appointmentService = appointmentService;
        this.patientDao = patientDao;
        this.medicDao = medicDao;
        this.examDao = examDao;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Prescription> findById(UUID id) {
        LOGGER.info("Finding prescription by id: {}", id);
        Optional<Prescription> prescription = prescriptionDao.findById(id);
        if(prescription.isPresent()){
            LOGGER.info("Prescription found: {}", prescription.get().getId());
        } else {
            LOGGER.warn("Prescription with id {} not found", id);
        }
        return prescription;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Prescription> findById(final UUID id, final AuthenticatedActor actor) {
        ClinicalDataAuthorization.requireActor(actor);
        final Optional<Prescription> prescription = findById(id);
        prescription.ifPresent(value -> ClinicalDataAuthorization.requireAccess(
                value.getPatient().getId(), value.getMedic().getId(), actor));
        return prescription;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Prescription> findAll(final PrescriptionFilter filter) {
        if (filter == null) {
            throw new InvalidParameterException("Prescription filter cannot be null");
        }

        final PrescriptionFilter normalizedFilter = normalizeFilter(filter);

        LOGGER.info(
                "Finding paginated prescriptions - appointmentId: {}, patientId: {}, isBought: {}, medicId: {}, page: {}, pageSize: {}",
                normalizedFilter.getAppointmentId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getIsBought(),
                normalizedFilter.getMedicId(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize());

        if (normalizedFilter.getAppointmentId() != null && normalizedFilter.getPatientId() != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        PaginatedResult<Prescription> result = prescriptionDao.findAll(
                normalizedFilter.getAppointmentId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getIsBought(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize(),
                normalizedFilter.getMedicId()
        );
        LOGGER.info("Found {} prescriptions", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Prescription> findAll(final PrescriptionFilter filter,
                                                  final AuthenticatedActor actor) {
        if (filter == null) {
            throw new InvalidParameterException("Prescription filter cannot be null");
        }
        final UUID patientId = ClinicalDataAuthorization.scope(
                filter.getPatientId(), actor, AuthenticatedActor.Role.PATIENT);
        final UUID medicId = ClinicalDataAuthorization.scope(
                filter.getMedicId(), actor, AuthenticatedActor.Role.MEDIC);
        return findAll(new PrescriptionFilter(filter.getAppointmentId(), patientId, medicId,
                filter.getIsBought(), filter.getPage(), filter.getPageSize()));
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought, int page, int pageSize, UUID medicId) {
        return findAll(new PrescriptionFilter(appointmentId, patientId, medicId, isBought, page, pageSize));
    }

    private PrescriptionFilter normalizeFilter(final PrescriptionFilter filter) {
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

    @Transactional
    @Override
    public Prescription create(final CreatePrescriptionCommand command, final AuthenticatedActor actor) {
        if (command == null) {
            throw new InvalidParameterException("Prescription command is required");
        }
        if (actor == null || actor.getRole() != AuthenticatedActor.Role.MEDIC) {
            throw new ForbiddenOperationException();
        }

        final UUID actorMedicId = actor.getRoleId();
        final Medic medic = medicDao.findById(actorMedicId)
                .orElseThrow(() -> new MedicNotFoundException("Medic not found with ID: " + actorMedicId));
        if (command.getMedicId() != null && !actorMedicId.equals(command.getMedicId())) {
            throw new ForbiddenOperationException("A medic cannot create a prescription on behalf of another medic");
        }
        if (command.getDescription() == null || command.getDescription().trim().isEmpty()) {
            throw new InvalidParameterException("Description is required");
        }
        if (command.getFrequency() == null || command.getFrequency().trim().isEmpty()) {
            throw new InvalidParameterException("Frequency is required");
        }

        final UUID effectivePatientId;
        if (command.getAppointmentId() != null) {
            final Appointment appointment = appointmentService.findById(command.getAppointmentId())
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
            requirePrescriptionRelationship(effectivePatientId, medic);
        }

        final Prescription created = createResolved(
                effectivePatientId,
                actorMedicId,
                command.getDescription().trim(),
                command.getFrequency().trim(),
                resolveCommandFiles(command.getFileIds()),
                command.getAppointmentId()
        );
        fileService.discardStagedFiles(command.getFileIds());
        return created;
    }

    private void requirePrescriptionRelationship(final UUID patientId, final Medic medic) {
        final String medicEmail = medic.getEmail();
        if (medicEmail == null || medicEmail.trim().isEmpty()) {
            throw new DataInconsistencyException("Medic has no email");
        }
        final boolean hasRelationship = appointmentService.hasAppointmentWithMedic(patientId, medicEmail)
                || examDao.hasExamBetweenMedicAndPatient(patientId, medicEmail)
                || prescriptionDao.hasPrescriptionBetweenMedicAndPatient(patientId, medicEmail);
        if (!hasRelationship) {
            throw new ForbiddenOperationException("The medic has no care relationship with the patient");
        }
    }

    private List<File> resolveCommandFiles(final List<UUID> fileIds) {
        final java.util.ArrayList<File> files = new java.util.ArrayList<>();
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

    @Transactional
    @Override
    public Prescription create(final UUID patientId, UUID medicId, String description, String frequency, List<File> prescriptionFiles,
                               UUID appointmentId) {
        LOGGER.info("Creating prescription for patient: {}, medic: {}, frequency: {} with {} prescription files, appointmentId: {}",
                patientId, medicId, frequency, prescriptionFiles != null ? prescriptionFiles.size() : 0, appointmentId);

        final UUID finalPatientId;
        final UUID finalMedicId;
        
        if (appointmentId != null) {
            Optional<Appointment> appointmentOpt = appointmentService.findById(appointmentId);
            if (!appointmentOpt.isPresent()) {
                LOGGER.error("Appointment not found with ID: {}", appointmentId);
                throw new InvalidParameterException("Appointment not found with ID: " + appointmentId.toString());
            }
            Appointment appointment = appointmentOpt.get();
            finalPatientId = appointment.getPatient().getId();
            finalMedicId = appointment.getMedic().getId();
            LOGGER.info("Prescription created from appointment: {} for patient: {} and medic: {}",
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
            LOGGER.info("Prescription created for patient: {} and medic: {}", finalPatientId, finalMedicId);
        }

        return createResolved(finalPatientId, finalMedicId, description, frequency, prescriptionFiles, appointmentId);
    }

    private Prescription createResolved(final UUID patientId,
                                        final UUID medicId,
                                        final String description,
                                        final String frequency,
                                        final List<File> prescriptionFiles,
                                        final UUID appointmentId) {
        UUID prescriptionFolderId = fileService.createFolder();
        if (prescriptionFolderId == null) {
            LOGGER.error("Failed to create prescription folder for prescription creation");
            throw new InvalidParameterException("Failed to create prescription folder");
        }
        LOGGER.info("Created prescription folder with ID: {} for prescription", prescriptionFolderId);

        final List<File> createdFiles = prescriptionFiles == null || prescriptionFiles.isEmpty()
                ? java.util.Collections.emptyList()
                : fileService.create(prescriptionFolderId, prescriptionFiles);
        if (createdFiles == null || createdFiles.stream().anyMatch(java.util.Objects::isNull)) {
            throw new InvalidParameterException("Failed to create prescription files");
        }

        Prescription createdPrescription = prescriptionDao.create(patientId, medicId, appointmentId,
                                                                  description, frequency, prescriptionFolderId);
        createdPrescription.setPrescriptionFiles(createdFiles);
        LOGGER.info("Successfully created prescription with ID: {} for patient: {} and medic: {}",
                createdPrescription.getId(), patientId, medicId);

        String patientEmail = null;
        String patientLocale = null;
        if (createdPrescription.getPatient() != null && createdPrescription.getPatient().getUser() != null) {
            patientEmail = createdPrescription.getPatient().getEmail();
            patientLocale = createdPrescription.getPatient().getUser().getLocale();
            LOGGER.info("PRESCRIPTION SERVICE: Patient locale from DB: '{}'", patientLocale);
        } else {
            LOGGER.warn("Could not get patient locale - patient or user is null for prescription: {}",
                    createdPrescription.getId());
        }
        if (patientEmail != null) {
            LOGGER.info("Sending prescription request email to patient: {}", patientEmail);
            emailService.sendPrescriptionRequestEmail(patientEmail, createdPrescription, patientLocale);
        } else {
            LOGGER.warn("Could not send prescription request email - patient email not available for prescription: {}",
                    createdPrescription.getId());
        }

        return createdPrescription;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByPatientUsername(UUID prescriptionId, String username) {
        if (prescriptionId == null || username == null) {
            throw new InvalidParameterException("Prescription ID and username cannot be null");
        }

        Optional<Prescription> prescriptionOpt = prescriptionDao.findById(prescriptionId);
        if (!prescriptionOpt.isPresent()) {
            return false;
        }
        Prescription prescription = prescriptionOpt.get();
        if (prescription.getPatient() == null || prescription.getPatient().getEmail() == null) {
            return false;
        }

        return prescription.getPatient().getEmail().equalsIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByMedicUsername(UUID prescriptionId, String username) {
        if (prescriptionId == null || username == null) {
            throw new InvalidParameterException("Prescription ID and username cannot be null");
        }

        Optional<Prescription> prescriptionOpt = prescriptionDao.findById(prescriptionId);
        if (!prescriptionOpt.isPresent()) {
            return false;
        }
        Prescription prescription = prescriptionOpt.get();
        if (prescription.getMedic() == null || prescription.getMedic().getEmail() == null) {
            return false;
        }

        return prescription.getMedic().getEmail().equalsIgnoreCase(username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasPrescriptionBetweenMedicAndPatient(UUID patientId, String medicEmail) {
        if (patientId == null || medicEmail == null || medicEmail.isBlank()) {
            LOGGER.warn("Invalid parameters when checking prescription access to patient {}", patientId);
            return false;
        }
        boolean hasHistory = prescriptionDao.hasPrescriptionBetweenMedicAndPatient(patientId, medicEmail);
        LOGGER.debug("Patient {} has prescriptions history with medic {}: {}", patientId, medicEmail, hasHistory);
        return hasHistory;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isFileOwnedByPatientUsername(UUID fileId, String username) {
        if(fileId == null || username == null || username.trim().isEmpty()) {
            throw new InvalidParameterException("File ID and username cannot be null or empty");
        }

        return prescriptionDao.isFileOwnedByPatientUsername(fileId, username);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isFileOwnedByMedicUsername(UUID fileId, String username) {
        if(fileId == null || username == null || username.trim().isEmpty()) {
            throw new InvalidParameterException("File ID and username cannot be null or empty");
        }

        return prescriptionDao.isFileOwnedByMedicUsername(fileId, username);
    }

}
