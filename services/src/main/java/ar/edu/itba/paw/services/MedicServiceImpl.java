package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    public MedicServiceImpl(final MedicDao medicDao, final UserService userService) {
        this.medicDao = medicDao;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    @Override
    public Medic findByUserId(final UUID userId) {
        return medicDao.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    @Override
    public Medic findById(final UUID id) {
        return medicDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Medic findByEmail(String email) {
        return medicDao.findByEmail(email);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Medic> findAll(UUID userId, String specialty, String licenseNumber) {
        return medicDao.findAll(userId, specialty, licenseNumber);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page,
            int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return medicDao.findAllPaginated(userId, specialty, licenseNumber, page, pageSize);
    }

    @Transactional
    @Override
    public Medic create(final UUID userId, final String licenseNumber, final String specialty) {
        // Trim input parameters
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;

        User user = userService.findById(userId);
        if (user == null) {
            LOGGER.error("User with id {} does not exist", userId.toString());
            throw new UserNotFoundException(
                    "User with id " + userId.toString() + " does not exist");
        }

        if (!medicDao.findAll(user.getId(), null, null).isEmpty()) {
            LOGGER.error("Medic with user id {} already exists", userId.toString());
            throw new DuplicateEntityException(
                    "Medic with user id " + userId.toString() + " already exists");
        }

        Medic medic = new Medic(user, trimmedLicenseNumber, trimmedSpecialty);
        return medicDao.create(medic);
    }

    @Transactional
    @Override
    public Medic update(final UUID id, final String licenseNumber, final String specialty, final String address,
            final String city, final String postalCode, final String country) {
        // Trim input parameters
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;

        Medic medic = medicDao.findById(id);
        if (medic == null) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }
        if (trimmedLicenseNumber != null) {
            medic.setLicenseNumber(trimmedLicenseNumber);
        }
        if (trimmedSpecialty != null) {
            medic.setSpecialty(trimmedSpecialty);
        }
        if (address != null) {
            medic.setAddress(address);
        }
        if (city != null) {
            medic.setCity(city);
        }
        if (postalCode != null) {
            medic.setPostalCode(postalCode);
        }
        if (country != null) {
            medic.setCountry(country);
        }

        return medicDao.update(medic);
    }

    @Transactional
    @Override
    public LocalTime getAppointmentDuration(final UUID id) {
        Medic medic = medicDao.findById(id);
        if (medic == null) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }
        return medic.getAppointmentDuration();
    }

    @Transactional
    @Override
    public Medic updateAppointmentDuration(final UUID id, final LocalTime appointmentDuration) {
        Medic medic = medicDao.findById(id);
        if (medic == null) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }

        medic.setAppointmentDuration(appointmentDuration);
        return medicDao.update(medic);
    }

    @Transactional
    @Override
    public void delete(final UUID id) {
        medicDao.delete(id);
    }

    @Transactional
    @Override
    public Medic createOrUpdateMedic(final String idNumber, final String firstName, final String lastName,
            final LocalDate dateOfBirth, final String email, final String mobile,
            final String licenseNumber, final String specialty, final String password, final String locale) {
        // Trim input parameters
        final String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;
        final String trimmedLicenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        final String trimmedSpecialty = specialty != null ? specialty.trim() : null;

        /*
         * If medic exists, update medic and user
         * If medic does not exist,
         * - Check if user with same ID number exists
         * - If user exists, update user and create new medic, linking to existing user
         * - If user does not exist, create both user and medic
         */

        List<Medic> existingMedics = medicDao.findAll(null, null, trimmedLicenseNumber);
        Medic existingMedic = existingMedics.isEmpty() ? null : existingMedics.get(0);
        if (existingMedic != null) {
            List<User> users = userService.findAll(null, existingMedic.getIdNumber(), null);
            if (users.isEmpty()) {
                LOGGER.error("User not found for existing medic with idNumber: {}",
                        existingMedic.getIdNumber());
                throw new UserNotFoundException(
                        "User not found for existing medic with idNumber: " + existingMedic.getIdNumber());
            }
            UUID userId = users.get(0).getId();
            userService.update(userId, firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile, locale);

            existingMedic.setSpecialty(trimmedSpecialty);
            return medicDao.update(existingMedic);
        } else {
            final List<User> existingUsers = userService.findAll(null, trimmedIdNumber, null);
            final User existingUser = existingUsers.isEmpty() ? null : existingUsers.get(0);
            if (existingUser == null) {
                User newUser = userService.create(trimmedIdNumber, firstName, lastName, dateOfBirth, trimmedEmail,
                        trimmedMobile, password, locale);
                Medic newMedic = new Medic(newUser, trimmedLicenseNumber, trimmedSpecialty);
                return medicDao.create(newMedic);
            } else {
                userService.update(existingUser.getId(), firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile,
                        locale);
                Medic newMedic = new Medic(existingUser, trimmedLicenseNumber, trimmedSpecialty);
                return medicDao.create(newMedic);
            }
        }
    }

    @Transactional
    @Override
    public Medic updateOfficeData(UUID medicId, String name, String address, String city,
            String postalCode, String country, LocalTime appointmentDuration) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        Medic existingMedic = medicDao.findById(medicId);
        if (existingMedic == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }

        if (name != null && name.trim().length() > 64) {
            throw new InvalidParameterException("Name cannot exceed 64 characters");
        }
        if (address != null && address.trim().length() > 128) {
            throw new InvalidParameterException("Address cannot exceed 128 characters");
        }
        if (city != null && city.trim().length() > 64) {
            throw new InvalidParameterException("City cannot exceed 64 characters");
        }
        if (postalCode != null && postalCode.trim().length() > 10) {
            throw new InvalidParameterException("Postal code cannot exceed 10 characters");
        }
        if (country != null && country.trim().length() > 64) {
            throw new InvalidParameterException("Country cannot exceed 64 characters");
        }

        return medicDao.updateOfficeData(medicId,
                name != null ? name.trim() : null,
                address != null ? address.trim() : null,
                city != null ? city.trim() : null,
                postalCode != null ? postalCode.trim() : null,
                country != null ? country.trim() : null,
                appointmentDuration);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        Medic existingMedic = medicDao.findById(medicId);
        if (existingMedic == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }

        return medicDao.getMedicSchedules(medicId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isLicenseNumberInUse(String licenseNumber, UUID excludeMedicId) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            return false;
        }

        List<Medic> medics = medicDao.findAll(null, null, licenseNumber.trim());

        // If no medics found with this license number, it's not in use
        if (medics.isEmpty()) {
            return false;
        }

        // If we found medics, check if any of them is different from the excluded one
        for (Medic medic : medics) {
            if (!medic.getId().equals(excludeMedicId)) {
                return true;
            }
        }

        return false;
    }

}
