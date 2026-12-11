package ar.edu.itba.paw.services;

import java.util.function.Predicate;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;
import ar.edu.itba.paw.model.ResourceRevision;

import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreatePatientCommand;
import ar.edu.itba.paw.interfaces.UpdatePatientCommand;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.*;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

        private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);
        private final PatientDao patientDao;
        private final UserService userService;
        private final EmailService emailService;
        private final AppointmentService appointmentService;
        private final ExamService examService;

        @Autowired
        public PatientServiceImpl(final PatientDao patientDao, final UserService userService,
                        final EmailService emailService, final AppointmentService appointmentService,
                        final ExamService examService) {
                this.patientDao = patientDao;
                this.userService = userService;
                this.emailService = emailService;
                this.appointmentService = appointmentService;
                this.examService = examService;
        }

        @Transactional(readOnly = true)
        @Override
        public boolean canViewSensitiveData(final UUID patientId, final AuthenticatedActor.Role role,
                        final UUID actorRoleId, final String username) {
                if (role == AuthenticatedActor.Role.PATIENT) {
                        return actorRoleId != null ? actorRoleId.equals(patientId)
                                        : findByEmail(username).map(patient -> patient.getId().equals(patientId))
                                                        .orElse(false);
                }
                return role == AuthenticatedActor.Role.MEDIC
                                && (appointmentService.hasAppointmentWithMedic(patientId, username)
                                                || examService.hasExamWithMedic(patientId, username));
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
                Optional<Patient> patient = patientDao.findDetailById(id);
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
        public Optional<Patient> findByAffiliateNumber(String affiliateNumber) {
                LOGGER.info("Finding patient by affiliateNumber: {}", affiliateNumber);
                Optional<Patient> patient = patientDao.findByAffiliateNumber(affiliateNumber);
                if (patient.isPresent()) {
                        LOGGER.info("Found patient with affiliateNumber: {}", affiliateNumber);
                } else {
                        LOGGER.warn("No patient found for affiliateNumber: {}", affiliateNumber);
                }
                return patient;
        }

        @Transactional(readOnly = true)
        @Override
        public PaginatedResult<Patient> findAll(final PatientFilter filter) {
                if (filter == null) {
                        throw new InvalidParameterException("Patient filter cannot be null");
                }

                final PatientFilter normalizedFilter = normalizeFilter(filter);

                LOGGER.info("Finding paginated patients - name: {}, affiliate: {}, idNumber: {}, coverage: {}, page: {}, pageSize: {}",
                                normalizedFilter.getName(),
                                normalizedFilter.getAffiliateNumber(),
                                normalizedFilter.getIdNumber(),
                                normalizedFilter.getCoverageName(),
                                normalizedFilter.getPage(),
                                normalizedFilter.getPageSize());

                PaginatedResult<Patient> result = patientDao.findAll(
                                null,
                                normalizedFilter.getName(),
                                normalizedFilter.getAffiliateNumber(),
                                normalizedFilter.getIdNumber(),
                                normalizedFilter.getCoverageName(),
                                normalizedFilter.getPage(),
                                normalizedFilter.getPageSize()
                );
                LOGGER.info("Found {} patients", result.getItems().size());
                return result;
        }

        @Transactional(readOnly = true)
        @Override
        public PaginatedResult<Patient> findAll(final String name, final String affiliateNumber, final String idNumber,
                        final String coverageName, int page, int pageSize) {
                return findAll(new PatientFilter(null, name, affiliateNumber, idNumber, coverageName, page, pageSize));
        }

        private PatientFilter normalizeFilter(final PatientFilter filter) {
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
        public boolean isAffiliateNumberInUse(String affiliateNumber, UUID excludePatientId) {
                if (affiliateNumber == null || affiliateNumber.trim().isEmpty()) {
                        LOGGER.info("Affiliate number is null or empty, cannot be in use");
                        return false;
                }

                return patientDao.isAffiliateNumberTaken(affiliateNumber.trim(), excludePatientId);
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

                // Trim affiliate number if not null
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                Patient updatedPatient = patientDao.update(id, coverageName, coveragePlan, trimmedAffiliateNumber);
                LOGGER.info("Successfully updated patient with ID: {}", id);
                return updatedPatient;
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

                Optional<User> existingUserByIdNumber = userService.findByIdNumber(trimmedIdNumber);
                Patient existingPatient = existingUserByIdNumber
                                .flatMap(user -> patientDao.findByUserId(user.getId()))
                                .orElse(null);
                if (existingPatient != null) {
                        LOGGER.info("Found existing patient with idNumber: {}, updating patient and user data",
                                        trimmedIdNumber);
                        Optional<User> existingPatientUser = userService.findByIdNumber(existingPatient.getIdNumber());
                        if (!existingPatientUser.isPresent()) {
                                LOGGER.error("User not found for existing patient with idNumber: {}",
                                                existingPatient.getIdNumber());
                                throw new UserNotFoundException("User not found for existing patient with idNumber: "
                                                + existingPatient.getIdNumber());
                        }
                        UUID userId = existingPatientUser.get().getId();
                        userService.update(userId, firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile,
                                        locale);

                        Patient updatedPatient = patientDao.update(existingPatient.getId(), coverageName, coveragePlan, trimmedAffiliateNumber);
                        LOGGER.info("Successfully updated existing patient with ID: {}", existingPatient.getId());
                        return updatedPatient;
                } else if (!existingUserByIdNumber.isPresent()) {
                        LOGGER.info("Creating new user and patient for idNumber: {}", trimmedIdNumber);
                        User newUser = userService.create(trimmedIdNumber, firstName, lastName, dateOfBirth,
                                        trimmedEmail, trimmedMobile, password, locale);
                        Patient createdPatient = patientDao.create(newUser.getId(), coverageName, coveragePlan, trimmedAffiliateNumber);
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
                        LOGGER.info("Found existing user for idNumber: {}, creating new patient", trimmedIdNumber);
                        User existingUser = existingUserByIdNumber.orElseThrow(() -> new DataInconsistencyException(
                                        "User should exist but was not found with idNumber: " + trimmedIdNumber));
                        userService.update(existingUser.getId(), firstName, lastName, dateOfBirth, trimmedEmail,
                                        trimmedMobile, locale);
                        Patient createdPatient = patientDao.create(existingUser.getId(), coverageName, coveragePlan, trimmedAffiliateNumber);
                        LOGGER.info("Successfully created new patient with ID: {} for existing user: {}",
                                        createdPatient.getId(), existingUser.getId());
                        return createdPatient;
                }

        }

        @Transactional
        @Override
        public Patient create(final CreatePatientCommand command) {
                if (command == null) {
                        throw new InvalidParameterException("Patient command cannot be null");
                }
                final String idNumber = requiredTrimmed(command.getIdNumber(), "ID number");
                final String email = requiredTrimmed(command.getEmail(), "Email");
                final String mobile = requiredTrimmed(command.getMobile(), "Mobile");
                final String affiliateNumber = requiredTrimmed(command.getAffiliateNumber(), "Affiliate number");
                validatePatientUniqueness(idNumber, email, mobile, affiliateNumber, null, null);

                final User user = userService.create(
                                idNumber, requiredTrimmed(command.getFirstName(), "First name"),
                                requiredTrimmed(command.getLastName(), "Last name"), command.getDateOfBirth(),
                                email, mobile, command.getPassword(), trimOrDefault(command.getLocale(), "es"));
                final Patient patient = patientDao.create(
                                user.getId(), requiredTrimmed(command.getCoverageName(), "Coverage name"),
                                requiredTrimmed(command.getCoveragePlan(), "Coverage plan"), affiliateNumber);
                try {
                        emailService.sendWelcomePatientEmail(email, trimOrDefault(command.getLocale(), "es"));
                } catch (Exception e) {
                        LOGGER.error("Could not send welcome email to patient {}", email, e);
                }
                return patient;
        }

        @Transactional
        @Override
        public Patient update(final UpdatePatientCommand command, final AuthenticatedActor actor,
                final Predicate<Patient> versionMatches) {
                if (command == null || command.getPatientId() == null) {
                        throw new InvalidParameterException("Patient ID cannot be null");
                }
                if (actor == null || actor.getRole() != AuthenticatedActor.Role.PATIENT
                                || !actor.getRoleId().equals(command.getPatientId())) {
                        throw new ForbiddenOperationException();
                }
                final Patient existing = patientDao.findByIdForUpdate(command.getPatientId())
                        .orElseThrow(PatientNotFoundException::new);
                if (!versionMatches.test(existing)) {
                        throw new StaleResourceException();
                }
                final User user = existing.getUser();
                final String firstName = merge(command.getFirstName(), existing.getFirstName());
                final String lastName = merge(command.getLastName(), existing.getLastName());
                final String email = merge(command.getEmail(), existing.getEmail());
                final String mobile = merge(command.getMobile(), existing.getMobile());
                final String locale = merge(command.getLocale(), user.getLocale());
                final String coverageName = merge(command.getCoverageName(), existing.getCoverageName());
                final String coveragePlan = merge(command.getCoveragePlan(), existing.getCoveragePlan());
                final String affiliateNumber = merge(command.getAffiliateNumber(), existing.getAffiliateNumber());
                validatePatientUniqueness(null, email, mobile, affiliateNumber, user.getId(), existing.getId());

                userService.update(user.getId(), firstName, lastName, existing.getDateOfBirth(), email, mobile, locale);
                existing.setUpdatedAt(ResourceRevision.next(existing.getUpdatedAt()));
                final Patient updated = patientDao.update(existing.getId(), coverageName, coveragePlan, affiliateNumber);
                patientDao.refreshAfterUpdate(updated);
                return updated;
        }

        @Transactional(readOnly = true)
        @Override
        public PatientStats getStats(final UUID patientId) {
                if (patientId == null) {
                        throw new InvalidParameterException("Patient ID cannot be null");
                }
                return patientDao.getStats(patientId).orElseThrow(PatientNotFoundException::new);
        }

        private void validatePatientUniqueness(final String idNumber, final String email, final String mobile,
                                               final String affiliateNumber, final UUID userId, final UUID patientId) {
                final Map<String, String> fieldErrors = new LinkedHashMap<>();
                if (idNumber != null && userService.isIdNumberInUse(idNumber, userId)) {
                        fieldErrors.put("idNumber", "alreadyExists");
                }
                if (userService.isEmailInUse(email, userId)) {
                        fieldErrors.put("email", "alreadyExists");
                }
                if (userService.isMobileInUse(mobile, userId)) {
                        fieldErrors.put("mobile", "alreadyExists");
                }
                if (patientDao.isAffiliateNumberTaken(affiliateNumber, patientId)) {
                        fieldErrors.put("affiliateNumber", "alreadyExists");
                }
                if (!fieldErrors.isEmpty()) {
                        throw new ConflictException(fieldErrors, "One or more unique fields already exist");
                }
        }

        private String requiredTrimmed(final String value, final String field) {
                if (value == null || value.trim().isEmpty()) {
                        throw new InvalidParameterException(field + " cannot be empty");
                }
                return value.trim();
        }

        private String merge(final String value, final String fallback) {
                return value == null || value.trim().isEmpty() ? fallback : value.trim();
        }

        private String trimOrDefault(final String value, final String fallback) {
                return value == null || value.trim().isEmpty() ? fallback : value.trim();
        }

}
