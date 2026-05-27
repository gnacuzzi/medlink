package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.model.exceptions.PrescriptionNotFoundException;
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

    @Autowired
    public PrescriptionServiceImpl(PrescriptionDao prescriptionDao, FileService fileService, EmailService emailService,
                                   AppointmentService appointmentService, PatientDao patientDao, MedicDao medicDao) {
        this.prescriptionDao = prescriptionDao;
        this.fileService = fileService;
        this.emailService = emailService;
        this.appointmentService = appointmentService;
        this.patientDao = patientDao;
        this.medicDao = medicDao;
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

        UUID prescriptionFolderId = fileService.createFolder();
        if (prescriptionFolderId == null) {
            LOGGER.error("Failed to create prescription folder for prescription creation");
            throw new InvalidParameterException("Failed to create prescription folder");
        }
        LOGGER.info("Created prescription folder with ID: {} for prescription", prescriptionFolderId);

        if (prescriptionFiles != null) {
            for (File prescriptionFile : prescriptionFiles) {
                File file = fileService.create(prescriptionFolderId, prescriptionFile.getFilename(), prescriptionFile.getFile());
                if (file == null) {
                    LOGGER.error("Failed to create prescription file for prescription creation");
                    throw new InvalidParameterException("Failed to create prescription file");
                }
                LOGGER.info("Added order file {} to prescription", prescriptionFile.getFilename());
            }
        }

        Prescription createdPrescription = prescriptionDao.create(finalPatientId, finalMedicId, appointmentId,
                                                                  description, frequency, prescriptionFolderId);
        LOGGER.info("Successfully created prescription with ID: {} for patient: {} and medic: {}",
                createdPrescription.getId(), finalPatientId, finalMedicId);

        Optional<Prescription> prescriptionWithFilesOpt = prescriptionDao.findById(createdPrescription.getId());
        Prescription prescriptionWithFiles = prescriptionWithFilesOpt.orElse(null);

        String patientEmail = null;
        String patientLocale = null;
        if (prescriptionWithFiles != null && prescriptionWithFiles.getPatient() != null
                && prescriptionWithFiles.getPatient().getUser() != null) {
            patientEmail = prescriptionWithFiles.getPatient().getEmail();
            patientLocale = prescriptionWithFiles.getPatient().getUser().getLocale();
            LOGGER.info("PRESCRIPTION SERVICE: Patient locale from DB: '{}'", patientLocale);
        } else {
            LOGGER.warn("Could not get patient locale - patient or user is null for prescription: {}",
                    prescriptionWithFiles != null ? prescriptionWithFiles.getId() : "null");
        }
        if (patientEmail != null) {
            LOGGER.info("Sending prescription request email to patient: {}", patientEmail);
            emailService.sendPrescriptionRequestEmail(patientEmail, prescriptionWithFiles, patientLocale);
        } else {
            LOGGER.warn("Could not send prescription request email - patient email not available for prescription: {}",
                    prescriptionWithFiles != null ? prescriptionWithFiles.getId() : "null");
        }

        return prescriptionWithFiles != null ? prescriptionWithFiles : createdPrescription;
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

    @Transactional
    @Override
    public Prescription update(UUID id, String description, String frequency) {
        LOGGER.info("Updating prescription with ID: {}, description: {}, frequency: {}",
                id, description != null, frequency != null);
        Optional<Prescription> prescriptionOpt = prescriptionDao.findById(id);
        if (!prescriptionOpt.isPresent()) {
            LOGGER.error("Prescription not found with id: {}", id);
            throw new PrescriptionNotFoundException("Prescription not found with id: " + id.toString());
        }
        if (description != null) {
            LOGGER.info("Updated description for prescription: {}", id);
        }
        if (frequency != null) {
            LOGGER.info("Updated frequency to '{}' for prescription: {}", frequency, id);
        }
        Prescription updatedPrescription = prescriptionDao.update(id, description, frequency);
        LOGGER.info("Successfully updated prescription with ID: {}", id);

        return updatedPrescription;
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        LOGGER.info("Deleting prescription with ID: {}", id);
        prescriptionDao.delete(id);
        LOGGER.info("Successfully deleted prescription with ID: {}", id);
    }
}
