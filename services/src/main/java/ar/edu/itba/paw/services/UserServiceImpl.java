package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.exceptions.UserNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    @Override
    public UserDto findById(UUID id) {
        User user = userDao.findById(id);
        return convertToDto(user);
    }

    @Override
    public List<UserDto> findAll(String email, String idNumber, String mobile) {
        List<User> users = userDao.findAll(email, idNumber, mobile);
        return users.stream().map(this::convertToDto).toList();
    }

    @Override
    public UserDto create(CreateUserRequestDto createUserRequestDto) {
        // TODO: implement password hash
        User user = userDao.create(new User(createUserRequestDto.idNumber(), createUserRequestDto.firstName(),
                createUserRequestDto.lastName(), createUserRequestDto.dateOfBirth(),
                createUserRequestDto.email(), createUserRequestDto.mobile(), passwordEncoder.encode(createUserRequestDto.password())));
        return convertToDto(user);
    }

    @Override
    public UserDto update(UUID id, UpdateUserRequestDto updateUserRequestDto) {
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
        user = userDao.update(user);
        return convertToDto(user);
    }

    @Override
    public void delete(UUID id) {
        userDao.delete(id);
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
