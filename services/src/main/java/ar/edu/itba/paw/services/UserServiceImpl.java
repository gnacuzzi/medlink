package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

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
    public User findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    public User findByIdNumber(String idNumber) {
        return userDao.findByIdNumber(idNumber);
    }

    @Override
    public User create(final String idNumber, final String firstName, final String lastName,
            final String email, final String mobile, final String passwordHash) {
        return userDao.create(idNumber, firstName, lastName, email, mobile, passwordHash);
    }

    @Override
    public User update(User user) {
        return userDao.update(user);
    }
}
