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
import java.util.List;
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
    public User findById(UUID id) {
        return userDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<User> findAll(String email, String idNumber, String mobile) {
        return userDao.findAll(email, idNumber, mobile);
    }

    @Transactional
    @Override
    public User create(final String idNumber, final String firstName, final String lastName, 
                      final LocalDate dateOfBirth, final String email, final String mobile,
                       final String password) {
        // Trim input parameters
        final String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;
        
        // TODO: implement password hash
        return userDao.create(new User(trimmedIdNumber, firstName, lastName, dateOfBirth,
                trimmedEmail, trimmedMobile, passwordEncoder.encode(password)));
    }

    @Transactional
    @Override
    public User update(final UUID id, final String firstName, final String lastName, 
                      final LocalDate dateOfBirth, final String email, final String mobile) {
        // Trim input parameters
        final String trimmedEmail = email != null ? email.trim() : null;
        final String trimmedMobile = mobile != null ? mobile.trim() : null;
        
        User user = userDao.findById(id);
        if (user == null) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setDateOfBirth(dateOfBirth);
        user.setEmail(trimmedEmail);
        user.setMobile(trimmedMobile);
        // TODO: implement password hash update
        return userDao.update(user);
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        userDao.delete(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isPatient(UUID id) {
        User user = userDao.findById(id);
        if (user == null) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        return userDao.isPatient(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMedic(UUID id) {
        User user = userDao.findById(id);
        if (user == null) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        return userDao.isMedic(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isEmailInUse(String email, UUID excludeUserId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        List<User> users = userDao.findAll(email.trim(), null, null);
        
        if (excludeUserId != null) {
            users = users.stream()
                    .filter(user -> !user.getId().equals(excludeUserId))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        return !users.isEmpty();
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMobileInUse(String mobile, UUID excludeUserId) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return false;
        }
        
        List<User> users = userDao.findAll(null, null, mobile.trim());
        
        if (excludeUserId != null) {
            users = users.stream()
                    .filter(user -> !user.getId().equals(excludeUserId))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        return !users.isEmpty();
    }
}
