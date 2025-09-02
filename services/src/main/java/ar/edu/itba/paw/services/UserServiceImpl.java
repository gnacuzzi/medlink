package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    @Autowired
    public UserServiceImpl(final UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDto findById(UUID id) {
        User user = userDao.findById(id);
        return convertToDto(user);
    }

    @Override
    public List<UserDto> findAll(String email, String idNumber) {
        List<User> users = userDao.findAll(email, idNumber);
        return users.stream().map(this::convertToDto).toList();
    }

    @Override
    public UserDto create(CreateUserRequestDto createUserRequestDto) {
        // TODO: implement password hash
        User user = userDao.create(new User(createUserRequestDto.getIdNumber(), createUserRequestDto.getFirstName(),
                createUserRequestDto.getLastName(), createUserRequestDto.getDateOfBirth(),
                createUserRequestDto.getEmail(), createUserRequestDto.getMobile(), "hardcoded_password"));
        return convertToDto(user);
    }

    @Override
    public UserDto update(UUID id, UpdateUserRequestDto updateUserRequestDto) {
        User user = userDao.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("User with id " + id + " does not exist");
        }
        user.setFirstName(updateUserRequestDto.getFirstName());
        user.setLastName(updateUserRequestDto.getLastName());
        user.setEmail(updateUserRequestDto.getEmail());
        user.setMobile(updateUserRequestDto.getMobile());
        // user.setPasswordHash(updateUserRequestDto.getPasswordHash());
        user = userDao.update(user);
        return convertToDto(user);
    }

    @Override
    public void delete(UUID id) {
        userDao.delete(id);
    }

    @Override
    public UserDto findByEmail(String email) {
        User user = userDao.findByEmail(email);
        return convertToDto(user);
    }

    @Override
    public UserDto findByIdNumber(String idNumber) {
        User user = userDao.findByIdNumber(idNumber);
        return convertToDto(user);
    }

    @Override
    public UserDto findByMobile(String mobile) {
        User user = userDao.findByMobile(mobile);
        return convertToDto(user);
    }

    private UserDto convertToDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(
                user.getId(),
                user.getIdNumber(),
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getEmail(),
                user.getMobile());
    }
}
