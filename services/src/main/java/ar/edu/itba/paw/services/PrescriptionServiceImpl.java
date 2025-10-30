package ar.edu.itba.paw.services;


import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;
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
    public Prescription findById(UUID id) {
        LOGGER.info("Finding prescription by id: {}", id);
        Prescription prescription = prescriptionDao.findById(id);
        if(prescription != null){
            LOGGER.info("Prescription found: {}", prescription.getId());
        } else {
            LOGGER.warn("Prescription with id {} not found", id);
        }
        return prescription;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought) {
        LOGGER.info("Finding prescriptions - appointmentId: {}, patientId: {}, isBought: {}", appointmentId, patientId, isBought);

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        List<Prescription> prescriptions = prescriptionDao.findAll(appointmentId, patientId, isBought);
        LOGGER.info("Found {} prescriptions matching criteria", prescriptions.size());
        return prescriptions;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Prescription> findAllPaginated(UUID appointmentId, UUID patientId, Boolean isBought, int page, int pageSize, UUID medicId) {
        LOGGER.info(
                "Finding paginated prescriptions - appointmentId: {}, patientId: {}, isBought: {}, medicId: {}, page: {}, pageSize: {}",
                appointmentId, patientId, isBought, medicId, page, pageSize);

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        if (page < 1) {
            LOGGER.warn("Invalid page number {} provided, defaulting to 1", page);
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            LOGGER.warn("Invalid page size {} provided, defaulting to 10", pageSize);
            pageSize = 10;
        }

        PaginatedResult<Prescription> result = prescriptionDao.findAllPaginated(appointmentId, patientId, isBought, page, pageSize,
                medicId);
        LOGGER.info("Found {} prescriptions", result.getItems().size());
        return result;
    }

    @Transactional
    @Override
    public Prescription create(final UUID patientId, UUID medicId, String description, String frequency, List<File> prescriptionFiles,
                               UUID appointmentId) {
        LOGGER.info("Creating prescription for patient: {}, medic: {}, frequency: {} with {} prescription files, appointmentId: {}",
                patientId, medicId, frequency, prescriptionFiles != null ? prescriptionFiles.size() : 0, appointmentId);

        Prescription prescription = new Prescription();

        if (appointmentId != null) {
            // Get the appointment to extract patient and medic info
            Appointment appointment = appointmentService.findById(appointmentId);
            if (appointment == null) {
                LOGGER.error("Appointment not found with ID: {}", appointmentId);
                throw new InvalidParameterException("Appointment not found with ID: " + appointmentId.toString());
            }
            prescription.setAppointment(appointment);
            prescription.setPatient(appointment.getPatient());
            prescription.setMedic(appointment.getMedic());
            LOGGER.info("Prescription created from appointment: {} for patient: {} and medic: {}",
                    appointmentId, appointment.getPatient().getId(), appointment.getMedic().getId());
        } else {
            Patient patient = patientDao.findById(patientId);
            if (patient == null) {
                LOGGER.error("Patient not found with ID: {}", patientId);
                throw new PatientNotFoundException("Patient not found with ID: " + patientId);
            }

            Medic medic = medicDao.findById(medicId);
            if (medic == null) {
                LOGGER.error("Medic not found with ID: {}", medicId);
                throw new MedicNotFoundException("Medic not found with ID: " + medicId);
            }

            prescription.setPatient(patient);
            prescription.setMedic(medic);
            LOGGER.info("Prescription created for patient: {} and medic: {}", patientId, medicId);
        }

        prescription.setDescription(description);
        prescription.setFrequency(frequency);

        UUID prescriptionFolderId = fileService.createFolder();
        if (prescriptionFolderId == null) {
            LOGGER.error("Failed to create prescription folder for prescription creation");
            throw new InvalidParameterException("Failed to create prescription folder");
        }
        LOGGER.info("Created prescription folder with ID: {} for prescription", prescriptionFolderId);

        for (File prescriptionFile : prescriptionFiles) {
            File file = fileService.create(prescriptionFolderId, prescriptionFile);
            if (file == null) {
                LOGGER.error("Failed to create prescription file for prescription creation");
                throw new InvalidParameterException("Failed to create prescription file");
            }
            LOGGER.info("Added order file {} to prescription", prescriptionFile.getFilename());
        }

        Prescription createdPrescription = prescriptionDao.create(prescription, prescriptionFolderId);
        LOGGER.info("Successfully created prescription with ID: {} for patient: {} and medic: {}",
                createdPrescription.getId(), patientId, medicId);

        Prescription prescriptionWithFiles = prescriptionDao.findById(createdPrescription.getId());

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

    @Transactional
    @Override
    public Prescription createFromExistingFolder(final UUID patientId, UUID medicId, String description, String frequency,
                                                 final UUID existingFolderId, UUID appointmentId) {
        LOGGER.info("Creating prescription from existing folder for patient: {}, medic: {}, frequency: {} using folder: {}",
                patientId, medicId, frequency, existingFolderId);

        if (existingFolderId == null) {
            LOGGER.error("Existing folder id is null");
            throw new InvalidParameterException("Existing folder id cannot be null");
        }

        Prescription prescription = new Prescription();

        if (appointmentId != null) {
            Appointment appointment = appointmentService.findById(appointmentId);
            if (appointment == null) {
                LOGGER.error("Appointment not found with ID: {}", appointmentId);
                throw new InvalidParameterException("Appointment not found with ID: " + appointmentId.toString());
            }
            prescription.setAppointment(appointment);
            prescription.setPatient(appointment.getPatient());
            prescription.setMedic(appointment.getMedic());
            LOGGER.info("Prescription created from appointment: {} for patient: {} and medic: {}",
                    appointmentId, appointment.getPatient().getId(), appointment.getMedic().getId());
        } else {
            Patient patient = patientDao.findById(patientId);
            if (patient == null) {
                LOGGER.error("Patient not found with ID: {}", patientId);
                throw new PatientNotFoundException("Patient not found with ID: " + patientId);
            }

            Medic medic = medicDao.findById(medicId);
            if (medic == null) {
                LOGGER.error("Medic not found with ID: {}", medicId);
                throw new MedicNotFoundException("Medic not found with ID: " + medicId);
            }

            prescription.setPatient(patient);
            prescription.setMedic(medic);
            LOGGER.info("Prescription created for patient: {} and medic: {}", patientId, medicId);
        }

        prescription.setDescription(description);
        prescription.setFrequency(frequency);

        UUID prescriptionFolderId = existingFolderId;

        Prescription createdPrescription = prescriptionDao.create(prescription, prescriptionFolderId);
        LOGGER.info("Successfully created prescription with ID: {} for patient: {} and medic: {}",
                createdPrescription.getId(), patientId, medicId);

        Prescription prescriptionWithFiles = prescriptionDao.findById(createdPrescription.getId());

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

        Prescription prescription = prescriptionDao.findById(prescriptionId);
        if (prescription == null || prescription.getPatient() == null || prescription.getPatient().getEmail() == null) {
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

        Prescription prescription = prescriptionDao.findById(prescriptionId);
        if (prescription == null || prescription.getMedic() == null || prescription.getMedic().getEmail() == null) {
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
        Prescription prescription = prescriptionDao.findById(id);
        if (prescription == null) {
            LOGGER.error("Prescription not found with id: {}", id);
            throw new PrescriptionNotFoundException("Prescription not found with id: " + id.toString());
        }
        if (description != null) {
            prescription.setDescription(description);
            LOGGER.info("Updated description for prescription: {}", id);
        }
        if (frequency != null) {
            prescription.setFrequency(frequency);
            LOGGER.info("Updated frequency to '{}' for prescription: {}", frequency, id);
        }
        Prescription updatedPrescription = prescriptionDao.update(id, prescription);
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
