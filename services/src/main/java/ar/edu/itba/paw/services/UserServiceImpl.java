package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;

import ar.edu.itba.paw.model.exceptions.UserNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;

    @Autowired
    public UserServiceImpl(final UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User findById(UUID id) {
        return userDao.findById(id);
    }

    @Override
    public List<User> findAll(String email, String idNumber, String mobile) {
        return userDao.findAll(email, idNumber, mobile);
    }

    @Override
    public User create(CreateUserRequestDto createUserRequestDto) {
        // TODO: implement password hash
        return userDao.create(new User(createUserRequestDto.idNumber(), createUserRequestDto.firstName(),
                createUserRequestDto.lastName(), createUserRequestDto.dateOfBirth(),
                createUserRequestDto.email(), createUserRequestDto.mobile(), "hardcoded_password"));
    }

    @Override
    public User update(UUID id, UpdateUserRequestDto updateUserRequestDto) {
        User user = userDao.findById(id);
        if (user == null) {
            LOGGER.error("User with id {} does not exist", id);
            throw new UserNotFoundException("User with id " + id + " does not exist");
        }
        user.setFirstName(updateUserRequestDto.firstName());
        user.setLastName(updateUserRequestDto.lastName());
        user.setEmail(updateUserRequestDto.email());
        user.setMobile(updateUserRequestDto.mobile());
        // user.setPasswordHash(updateUserRequestDto.getPasswordHash());
        return userDao.update(user);
    }

    @Override
    public void delete(UUID id) {
        userDao.delete(id);
    }
}
