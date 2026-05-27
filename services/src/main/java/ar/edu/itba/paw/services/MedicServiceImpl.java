package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class MedicServiceImpl implements MedicService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicServiceImpl.class);
    private final MedicDao medicDao;
    private final UserService userService;
    private final EmailService emailService;

    @Autowired
    public MedicServiceImpl(final MedicDao medicDao, final UserService userService, final EmailService emailService) {
        this.medicDao = medicDao;
        this.userService = userService;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Medic> findByUserId(final UUID userId) {
        LOGGER.info("Finding medic by user ID: {}", userId);
        Optional<Medic> medicOpt = medicDao.findByUserId(userId);
        if (medicOpt.isPresent()) {
            LOGGER.info("Found medic with ID: {} for user: {}, specialty: {}", medicOpt.get().getId(), userId, medicOpt.get().getSpecialty());
        } else {
            LOGGER.warn("No medic found for user ID: {}", userId);
        }
        return medicOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Medic> findById(final UUID id) {
        LOGGER.info("Finding medic by ID: {}", id);
        Optional<Medic> medicOpt = medicDao.findById(id);
        if (medicOpt.isPresent()) {
            LOGGER.info("Found medic with ID: {}, license: {}, specialty: {}", id, medicOpt.get().getLicenseNumber(), medicOpt.get().getSpecialty());
        } else {
            LOGGER.warn("Medic not found with ID: {}", id);
        }
        return medicOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Medic> findByEmail(String email) {
        LOGGER.info("Finding medic by email: {}", email);
        Optional<Medic> medicOpt = medicDao.findByEmail(email);
        if (medicOpt.isPresent()) {
            LOGGER.info("Found medic with ID: {} for email: {}, specialty: {}", medicOpt.get().getId(), email, medicOpt.get().getSpecialty());
        } else {
            LOGGER.warn("No medic found for email: {}", email);
        }
        return medicOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Medic> findByLicenseNumber(String licenseNumber) {
        LOGGER.info("Finding medic by license number: {}", licenseNumber);
        Optional<Medic> medicOpt = medicDao.findByLicenseNumber(licenseNumber);
        if (medicOpt.isPresent()) {
            LOGGER.info("Found medic with ID: {} for license number: {}", medicOpt.get().getId(), licenseNumber);
        } else {
            LOGGER.warn("No medic found for license number: {}", licenseNumber);
        }
        return medicOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Medic> findAll(final MedicFilter filter) {
        if (filter == null) {
            throw new InvalidParameterException("Medic filter cannot be null");
        }

        final MedicFilter normalizedFilter = normalizeFilter(filter);

        LOGGER.info("Finding paginated medics - userId: {}, specialty: {}, licenseNumber: {}, page: {}, pageSize: {}", 
                   null, normalizedFilter.getSpecialty(), normalizedFilter.getLicenseNumber(),
                   normalizedFilter.getPage(), normalizedFilter.getPageSize());
        PaginatedResult<Medic> result = medicDao.findAll(
                null,
                normalizedFilter.getSpecialty(),
                normalizedFilter.getLicenseNumber(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize()
        );
        LOGGER.info("Found {} medics", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Medic> findAll(UUID userId, String specialty, String licenseNumber, int page,
            int pageSize) {
        LOGGER.info("Finding paginated medics - userId: {}, specialty: {}, licenseNumber: {}, page: {}, pageSize: {}",
                   userId, specialty, licenseNumber, page, pageSize);

        if (page < PaginationConstants.MIN_PAGE) {
            LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }

        PaginatedResult<Medic> result = medicDao.findAll(userId, specialty, licenseNumber, page, pageSize);
        LOGGER.info("Found {} medics", result.getItems().size());
        return result;
    }

    private MedicFilter normalizeFilter(final MedicFilter filter) {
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
    public Medic create(final UUID userId, final String licenseNumber, final String specialty) {
        LOGGER.info("Creating medic for user: {}, license: {}, specialty: {}", userId, licenseNumber, specialty);
        // Trim input parameters
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;

        Optional<User> userOpt = userService.findById(userId);
        if (!userOpt.isPresent()) {
            LOGGER.error("User with id {} does not exist", userId.toString());
            throw new UserNotFoundException(
                    "User with id " + userId.toString() + " does not exist");
        }
        User user = userOpt.get();

        if (medicDao.findByUserId(user.getId()).isPresent()) {
            LOGGER.error("Medic with user id {} already exists", userId.toString());
            throw new DuplicateEntityException(
                    "Medic with user id " + userId.toString() + " already exists");
        }

        Medic createdMedic = medicDao.create(userId, trimmedLicenseNumber, trimmedSpecialty);
        LOGGER.info("Successfully created medic with ID: {} for user: {}", createdMedic.getId(), userId);
        return createdMedic;
    }

    @Transactional
    @Override
    public Medic update(final UUID id, final String licenseNumber, final String specialty, final String address,
            final String city, final String postalCode, final String country) {
        LOGGER.info("Updating medic with ID: {}, license: {}, specialty: {}", id, licenseNumber, specialty);
        // Trim input parameters
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;

        Optional<Medic> medicOpt = medicDao.findById(id);
        if (!medicOpt.isPresent()) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }

        Medic updatedMedic = medicDao.update(id, trimmedLicenseNumber, trimmedSpecialty, address, city, postalCode, country);
        LOGGER.info("Successfully updated medic with ID: {}", id);
        return updatedMedic;
    }

    @Transactional
    @Override
    public LocalTime getAppointmentDuration(final UUID id) {
        LOGGER.info("Getting appointment duration for medic: {}", id);
        Optional<Medic> medicOpt = medicDao.findById(id);
        if (!medicOpt.isPresent()) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }
        Medic medic = medicOpt.get();
        LocalTime duration = medic.getAppointmentDuration();
        LOGGER.info("Appointment duration for medic {}: {}", id, duration);
        return duration;
    }

    @Transactional
    @Override
    public Medic updateAppointmentDuration(final UUID id, final LocalTime appointmentDuration) {
        LOGGER.info("Updating appointment duration for medic: {} to: {}", id, appointmentDuration);
        Optional<Medic> medicOpt = medicDao.findById(id);
        if (!medicOpt.isPresent()) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }
        Medic medic = medicOpt.get();

        Medic updatedMedic = medicDao.updateOfficeData(id, medic.getName(), medic.getAddress(), medic.getCity(), 
                                                       medic.getPostalCode(), medic.getCountry(), appointmentDuration);
        LOGGER.info("Successfully updated appointment duration for medic: {} to: {}", id, appointmentDuration);
        return updatedMedic;
    }

    @Transactional
    @Override
    public void delete(final UUID id) {
        LOGGER.info("Deleting medic with ID: {}", id);
        medicDao.delete(id);
        LOGGER.info("Successfully deleted medic with ID: {}", id);
    }

    @Transactional
    @Override
    public Medic createOrUpdateMedic(final String idNumber, final String firstName, final String lastName,
            final LocalDate dateOfBirth, final String email, final String mobile,
            final String licenseNumber, final String specialty, final String password, final String locale,
            final String name, final String address, final String city, final String postalCode, final String country) {
        LOGGER.info("Creating or updating medic - idNumber: {}, email: {}, license: {}, specialty: {}", 
                   idNumber, email, licenseNumber, specialty);
        LOGGER.info("Office data received - name: {}, address: {}, city: {}, postalCode: {}, country: {}",
                   name, address, city, postalCode, country);
        // Trim input parameters
        final String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;
        final String trimmedname = name != null ? name.trim() : null;
        final String trimmedAddress = address != null ? address.trim() : null;
        final String trimmedCity = city != null ? city.trim() : null;
        final String trimmedPostalCode = postalCode != null ? postalCode.trim() : null;
        final String trimmedCountry = country != null ? country.trim() : null;

        /*
         * If medic exists, update medic and user
         * If medic does not exist,
         * - Check if user with same ID number exists
         * - If user exists, update user and create new medic, linking to existing user
         * - If user does not exist, create both user and medic
         */

        Medic existingMedic = medicDao.findByLicenseNumber(trimmedLicenseNumber).orElse(null);
        if (existingMedic != null) {
            LOGGER.info("Found existing medic with license: {}, updating medic and user data", trimmedLicenseNumber);
            Optional<User> existingMedicUser = userService.findByIdNumber(existingMedic.getIdNumber());
            if (!existingMedicUser.isPresent()) {
                LOGGER.error("User not found for existing medic with idNumber: {}",
                        existingMedic.getIdNumber());
                throw new UserNotFoundException(
                        "User not found for existing medic with idNumber: " + existingMedic.getIdNumber());
            }
            UUID userId = existingMedicUser.get().getId();
            userService.update(userId, firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile, locale);

            Medic updatedMedic = medicDao.update(existingMedic.getId(), trimmedLicenseNumber, trimmedSpecialty, 
                                                  null, null, null, null);
            medicDao.updateOfficeData(existingMedic.getId(),
                    trimmedname,
                    trimmedAddress,
                    trimmedCity,
                    trimmedPostalCode,
                    trimmedCountry,
                    LocalTime.of(0, 30));
            LOGGER.info("Successfully updated existing medic with ID: {}", existingMedic.getId());
            return updatedMedic;
        } else {
            final User existingUser = userService.findByIdNumber(trimmedIdNumber).orElse(null);
            if (existingUser == null) {
                LOGGER.info("Creating new user and medic for idNumber: {}", trimmedIdNumber);
                User newUser = userService.create(trimmedIdNumber, firstName, lastName, dateOfBirth, trimmedEmail,
                        trimmedMobile, password, locale);
                LOGGER.info("Setting office data on new medic - name: {}, address: {}, city: {}, postalCode: {}, country: {}",
                           trimmedname, trimmedAddress, trimmedCity, trimmedPostalCode, trimmedCountry);
                Medic createdMedic = medicDao.create(newUser.getId(), trimmedLicenseNumber, trimmedSpecialty);
                medicDao.updateOfficeData(createdMedic.getId(),
                        trimmedname,
                        trimmedAddress,
                        trimmedCity,
                        trimmedPostalCode,
                        trimmedCountry,
                        LocalTime.of(0, 30));
                LOGGER.info("Successfully created new medic with ID: {} for new user: {}", createdMedic.getId(), newUser.getId());
                
                // Send welcome email to new medic
                try {
                        emailService.sendWelcomeMedicEmail(trimmedEmail, locale);
                        LOGGER.info("Welcome email sent successfully to new medic: {}", trimmedEmail);
                } catch (Exception e) {
                        LOGGER.error("Error sending welcome email to medic: {}", e.getMessage(), e);
                }
                
                return createdMedic;
            } else {
                LOGGER.info("Found existing user for idNumber: {}, creating new medic", trimmedIdNumber);
                userService.update(existingUser.getId(), firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile,
                        locale);
                Medic createdMedic = medicDao.create(existingUser.getId(), trimmedLicenseNumber, trimmedSpecialty);
                medicDao.updateOfficeData(createdMedic.getId(),
                        trimmedname,
                        trimmedAddress,
                        trimmedCity,
                        trimmedPostalCode,
                        trimmedCountry,
                        LocalTime.of(0, 30));
                LOGGER.info("Successfully created new medic with ID: {} for existing user: {}", createdMedic.getId(), existingUser.getId());
                return createdMedic;
            }
        }
    }

    @Transactional
    @Override
    public Medic updateOfficeData(UUID medicId, String name, String address, String city,
            String postalCode, String country, LocalTime appointmentDuration) {
        LOGGER.info("Updating office data for medic: {}, appointment duration: {}", medicId, appointmentDuration);
        if (medicId == null) {
            LOGGER.error("Attempted to update office data with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        Optional<Medic> existingMedicOpt = medicDao.findById(medicId);
        if (!existingMedicOpt.isPresent()) {
            LOGGER.error("Medic with ID {} not found for office data update", medicId);
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }
        Medic existingMedic = existingMedicOpt.get();

        if (name != null && name.trim().length() > 64) {
            LOGGER.error("Name exceeds 64 characters for medic: {}", medicId);
            throw new InvalidParameterException("Name cannot exceed 64 characters");
        }
        if (address != null && address.trim().length() > 128) {
            LOGGER.error("Address exceeds 128 characters for medic: {}", medicId);
            throw new InvalidParameterException("Address cannot exceed 128 characters");
        }
        if (city != null && city.trim().length() > 64) {
            LOGGER.error("City exceeds 64 characters for medic: {}", medicId);
            throw new InvalidParameterException("City cannot exceed 64 characters");
        }
        if (postalCode != null && postalCode.trim().length() > 10) {
            LOGGER.error("Postal code exceeds 10 characters for medic: {}", medicId);
            throw new InvalidParameterException("Postal code cannot exceed 10 characters");
        }
        if (country != null && country.trim().length() > 64) {
            LOGGER.error("Country exceeds 64 characters for medic: {}", medicId);
            throw new InvalidParameterException("Country cannot exceed 64 characters");
        }

        Medic updatedMedic = medicDao.updateOfficeData(medicId,
                name != null ? name.trim() : null,
                address != null ? address.trim() : null,
                city != null ? city.trim() : null,
                postalCode != null ? postalCode.trim() : null,
                country != null ? country.trim() : null,
                appointmentDuration);
        LOGGER.info("Successfully updated office data for medic: {}", medicId);
        return updatedMedic;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        LOGGER.info("Getting schedules for medic: {}", medicId);
        if (medicId == null) {
            LOGGER.error("Attempted to get schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        Optional<Medic> existingMedicOpt = medicDao.findById(medicId);
        if (!existingMedicOpt.isPresent()) {
            LOGGER.error("Medic with ID {} not found for schedule retrieval", medicId);
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }
        Medic existingMedic = existingMedicOpt.get();

        List<Schedule> schedules = medicDao.getMedicSchedules(medicId);
        LOGGER.info("Found {} schedules for medic: {}", schedules.size(), medicId);
        return schedules;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isLicenseNumberInUse(String licenseNumber, UUID excludeMedicId) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            return false;
        }

        return medicDao.findByLicenseNumber(licenseNumber.trim())
                .map(medic -> !medic.getId().equals(excludeMedicId))
                .orElse(false);
    }

}
