package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.*;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

        private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);
        private final PatientDao patientDao;
        private final UserService userService;
        private final EmailService emailService;

        @Autowired
        public PatientServiceImpl(final PatientDao patientDao, final UserService userService,
                        final EmailService emailService) {
                this.patientDao = patientDao;
                this.userService = userService;
                this.emailService = emailService;
        }

        @Transactional(readOnly = true)
        @Override
        public Optional<Patient> findByUserId(final UUID userId) {
                LOGGER.info("Finding patient by user ID: {}", userId);
                Optional<Patient> patient = patientDao.findByUserId(userId);
                if (patient.isPresent()) {
                        LOGGER.info("Found patient with ID: {} for user: {}, coverage: {}", patient.get().getId(), userId,
                                        patient.get().getCoverageName());
                } else {
                        LOGGER.warn("No patient found for user ID: {}", userId);
                }
                return patient;
        }

        @Transactional(readOnly = true)
        @Override
        public Optional<Patient> findById(final UUID id) {
                LOGGER.info("Finding patient by ID: {}", id);
                Optional<Patient> patient = patientDao.findById(id);
                if (patient.isPresent()) {
                        LOGGER.info("Found patient with ID: {}, affiliate: {}, coverage: {}", id,
                                        patient.get().getAffiliateNumber(), patient.get().getCoverageName());
                } else {
                        LOGGER.warn("Patient not found with ID: {}", id);
                }
                return patient;
        }

        @Transactional(readOnly = true)
        @Override
        public Optional<Patient> findByEmail(String email) {
                LOGGER.info("Finding patient by email: {}", email);
                Optional<Patient> patient = patientDao.findByEmail(email);
                if (patient.isPresent()) {
                        LOGGER.info("Found patient with ID: {} for email: {}, coverage: {}", patient.get().getId(), email,
                                        patient.get().getCoverageName());
                } else {
                        LOGGER.warn("No patient found for email: {}", email);
                }
                return patient;
        }

        @Transactional(readOnly = true)
        @Override
        public List<Patient> findAll(final String affiliateNumber, final String idNumber, final String coverageName) {
                LOGGER.info("Finding all patients - affiliate: {}, idNumber: {}, coverage: {}",
                                affiliateNumber, idNumber, coverageName);
                List<Patient> patients = patientDao.findAll(null, affiliateNumber, idNumber, coverageName);
                LOGGER.info("Found {} patients matching criteria", patients.size());
                return patients;
        }

        @Transactional(readOnly = true)
        @Override
        public PaginatedResult<Patient> findAllPaginated(final String affiliateNumber, final String idNumber,
                        final String coverageName, int page, int pageSize) {
                LOGGER.info("Finding paginated patients - affiliate: {}, idNumber: {}, coverage: {}, page: {}, pageSize: {}",
                                affiliateNumber, idNumber, coverageName, page, pageSize);

                if (page < PaginationConstants.MIN_PAGE) {
                        LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
                        page = PaginationConstants.DEFAULT_PAGE;
                }
                if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
                        LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
                        pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
                }

                PaginatedResult<Patient> result = patientDao.findAllPaginated(null, affiliateNumber,
                                idNumber, coverageName, page, pageSize);
                LOGGER.info("Found {} patients", result.getItems().size());
                return result;
        }

        @Transactional
        @Override
        public Patient create(UUID userId, String coverageName, String coveragePlan, String affiliateNumber) {
                LOGGER.info("Creating patient for user: {}, coverage: {}, affiliate: {}", userId, coverageName,
                                affiliateNumber);

                Optional<User> userOpt = userService.findById(userId);
                if (!userOpt.isPresent()) {
                        LOGGER.error("User with id {} does not exist", userId);
                        throw new UserNotFoundException(
                                        "User with id " + userId + " does not exist");
                }
                User user = userOpt.get();
                if (!patientDao.findAll(user.getId(), null, null, null).isEmpty()) {
                        LOGGER.error("Patient with user id {} already exists", userId);
                        throw new DuplicateEntityException(
                                        "Patient with user id " + userId
                                                        + " already exists");
                }

                // Trim affiliate number if not null
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                Patient patient = new Patient(user, coverageName, coveragePlan, trimmedAffiliateNumber);
                Patient createdPatient = patientDao.create(patient);
                LOGGER.info("Successfully created patient with ID: {} for user: {}", createdPatient.getId(), userId);
                return createdPatient;
        }

        @Transactional
        @Override
        public Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber) {
                LOGGER.info("Updating patient with ID: {}, coverage: {}, affiliate: {}", id, coverageName,
                                affiliateNumber);
                Optional<Patient> existingPatientOpt = patientDao.findById(id);
                if (!existingPatientOpt.isPresent()) {
                        LOGGER.error("Patient with id {} does not exist", id);
                        throw new PatientNotFoundException("Patient with id " + id + " does not exist");
                }
                Patient existingPatient = existingPatientOpt.get();

                // Trim affiliate number if not null
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                existingPatient.setCoverageName(coverageName);
                existingPatient.setCoveragePlan(coveragePlan);
                existingPatient.setAffiliateNumber(trimmedAffiliateNumber);
                Patient updatedPatient = patientDao.update(existingPatient);
                LOGGER.info("Successfully updated patient with ID: {}", id);
                return updatedPatient;
        }

        @Transactional
        @Override
        public void delete(final UUID id) {
                LOGGER.info("Deleting patient with ID: {}", id);
                patientDao.delete(id);
                LOGGER.info("Successfully deleted patient with ID: {}", id);
        }

        @Transactional
        @Override
        public Patient createOrUpdatePatient(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                        String email, String mobile, String coverageName, String coveragePlan, String affiliateNumber,
                        String password, String locale) {
                LOGGER.info("Creating or updating patient - idNumber: {}, email: {}, coverage: {}, affiliate: {}",
                                idNumber, email, coverageName, affiliateNumber);

                /*
                 * If patient exists, update patient and user
                 * If patient does not exist,
                 * - Check if user with same ID number exists
                 * - If user exists, update user and create new patient, linking to existing
                 * user
                 * - If user does not exist, create both user and patient
                 */

                // Trim input strings if not null
                String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
                String trimmedEmail = email != null ? email.trim() : null;
                String trimmedMobile = mobile != null ? mobile.trim() : null;
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                // Busco el Patient por idNumber
                List<Patient> existingPatients = patientDao.findAll(null, null, trimmedIdNumber, null);
                Patient existingPatient = existingPatients.isEmpty() ? null : existingPatients.get(0);
                if (existingPatient != null) {
                        LOGGER.info("Found existing patient with idNumber: {}, updating patient and user data",
                                        trimmedIdNumber);
                        List<User> users = userService.findAll(null, existingPatient.getIdNumber(), null);
                        if (users.isEmpty()) {
                                LOGGER.error("User not found for existing patient with idNumber: {}",
                                                existingPatient.getIdNumber());
                                throw new UserNotFoundException("User not found for existing patient with idNumber: "
                                                + existingPatient.getIdNumber());
                        }
                        UUID userId = users.get(0).getId();
                        userService.update(userId, firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile,
                                        locale);

                        existingPatient.setCoverageName(coverageName);
                        existingPatient.setCoveragePlan(coveragePlan);
                        existingPatient.setAffiliateNumber(trimmedAffiliateNumber);
                        Patient updatedPatient = patientDao.update(existingPatient);
                        LOGGER.info("Successfully updated existing patient with ID: {}", existingPatient.getId());
                        return updatedPatient;
                } else if (userService.findAll(null, trimmedIdNumber, null).isEmpty()) {
                        LOGGER.info("Creating new user and patient for idNumber: {}", trimmedIdNumber);
                        User newUser = userService.create(trimmedIdNumber, firstName, lastName, dateOfBirth,
                                        trimmedEmail, trimmedMobile, password, locale);
                        Patient newPatient = new Patient(newUser, coverageName, coveragePlan, trimmedAffiliateNumber);
                        Patient createdPatient = patientDao.create(newPatient);
                        LOGGER.info("Successfully created new patient with ID: {} for new user: {}",
                                        createdPatient.getId(), newUser.getId());

                        // Send welcome email to new patient
                        try {
                                emailService.sendWelcomePatientEmail(trimmedEmail, locale);
                                LOGGER.info("Welcome email sent successfully to new patient: {}", trimmedEmail);
                        } catch (Exception e) {
                                LOGGER.error("Error sending welcome email to patient: {}", e.getMessage(), e);
                        }

                        return createdPatient;
                } else {
                        List<User> existingUsers = userService.findAll(null, trimmedIdNumber, null);
                        if (existingUsers.isEmpty()) {
                                LOGGER.error("User should exist but was not found with idNumber: {}", trimmedIdNumber);
                                throw new DataInconsistencyException(
                                                "User should exist but was not found with idNumber: "
                                                                + trimmedIdNumber);
                        }
                        LOGGER.info("Found existing user for idNumber: {}, creating new patient", trimmedIdNumber);
                        User existingUser = existingUsers.get(0);
                        userService.update(existingUser.getId(), firstName, lastName, dateOfBirth, trimmedEmail,
                                        trimmedMobile, locale);
                        Patient newPatient = new Patient(existingUser, coverageName, coveragePlan,
                                        trimmedAffiliateNumber);
                        Patient createdPatient = patientDao.create(newPatient);
                        LOGGER.info("Successfully created new patient with ID: {} for existing user: {}",
                                        createdPatient.getId(), existingUser.getId());
                        return createdPatient;
                }

        }

}
