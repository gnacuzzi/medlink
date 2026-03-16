package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;

import ar.edu.itba.paw.model.exceptions.UserNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserDao userDao, final PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findById(UUID id) {
        LOGGER.info("Finding user by ID: {}", id);
        Optional<User> user = userDao.findById(id);
        if (user.isPresent()) {
            LOGGER.info("Found user with ID: {}, email: {}, name: {} {}", id, user.get().getEmail(), user.get().getFirstName(),
                    user.get().getLastName());
        } else {
            LOGGER.warn("User not found with ID: {}", id);
        }
        return user;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findByEmail(String email) {
        LOGGER.info("Finding user by email: {}", email);
        Optional<User> user = userDao.findByEmail(email);
        if (user.isPresent()) {
            LOGGER.info("Found user with email: {}", email);
        } else {
            LOGGER.warn("User not found with email: {}", email);
        }
        return user;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findByIdNumber(String idNumber) {
        LOGGER.info("Finding user by idNumber: {}", idNumber);
        Optional<User> user = userDao.findByIdNumber(idNumber);
        if (user.isPresent()) {
            LOGGER.info("Found user with idNumber: {}", idNumber);
        } else {
            LOGGER.warn("User not found with idNumber: {}", idNumber);
        }
        return user;
    }

    @Transactional
    @Override
    public User create(final String idNumber, final String firstName, final String lastName,
            final LocalDate dateOfBirth, final String email, final String mobile,
            final String password, final String locale) {
        LOGGER.info("Creating user - idNumber: {}, email: {}, name: {} {}", idNumber, email, firstName, lastName);
        // Trim input parameters
        final String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;

        LOGGER.info("Encoding password for new user with idNumber: {}", trimmedIdNumber);

        //el dao es el que crea la instancia no el service, el dao tiene que recibir los parametros
        User createdUser = userDao.create(new User(trimmedIdNumber, firstName, lastName, dateOfBirth,
                trimmedEmail, trimmedMobile, passwordEncoder.encode(password), locale));
        LOGGER.info("Successfully created user with ID: {} for idNumber: {}", createdUser.getId(), trimmedIdNumber);
        return createdUser;
    }

    @Transactional
    @Override
    public User update(final UUID id, final String firstName, final String lastName,
            final LocalDate dateOfBirth, final String email, final String mobile, final String locale) {
        LOGGER.info("Updating user with ID: {}, email: {}, name: {} {}", id, email, firstName, lastName);
        // Trim input parameters
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;

        Optional<User> userOpt = userDao.findById(id);
        if (!userOpt.isPresent()) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        User user = userOpt.get();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setDateOfBirth(dateOfBirth);
        user.setEmail(trimmedEmail);
        user.setMobile(trimmedMobile);
        user.setLocale(locale);

        User updatedUser = userDao.update(user);
        LOGGER.info("Successfully updated user with ID: {}", id);
        return updatedUser;
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        LOGGER.info("Deleting user with ID: {}", id);
        userDao.delete(id);
        LOGGER.info("Successfully deleted user with ID: {}", id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isPatient(UUID id) {
        LOGGER.info("Checking if user with ID: {} is a patient", id);
        Optional<User> userOpt = userDao.findById(id);
        if (!userOpt.isPresent()) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        boolean isPatient = userDao.isPatient(id);
        LOGGER.info("User with ID: {} is patient: {}", id, isPatient);
        return isPatient;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMedic(UUID id) {
        LOGGER.info("Checking if user with ID: {} is a medic", id);
        Optional<User> userOpt = userDao.findById(id);
        if (!userOpt.isPresent()) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        boolean isMedic = userDao.isMedic(id);
        LOGGER.info("User with ID: {} is medic: {}", id, isMedic);
        return isMedic;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isEmailInUse(String email, UUID excludeUserId) {
        if (email == null || email.trim().isEmpty()) {
            LOGGER.info("Email is null or empty, cannot be in use");
            return false;
        }

        return userDao.isEmailTaken(email.trim(), excludeUserId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMobileInUse(String mobile, UUID excludeUserId) {
        if (mobile == null || mobile.trim().isEmpty()) {
            LOGGER.info("Mobile number is null or empty, cannot be in use");
            return false;
        }

        return userDao.isMobileTaken(mobile.trim(), excludeUserId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isIdNumberInUse(String idNumber, UUID excludeUserId) {
        if (idNumber == null || idNumber.trim().isEmpty()) {
            LOGGER.info("ID number is null or empty, cannot be in use");
            return false;
        }

        return userDao.isIdNumberTaken(idNumber.trim(), excludeUserId);
    }

}
