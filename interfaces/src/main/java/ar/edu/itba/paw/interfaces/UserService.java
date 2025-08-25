package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.util.UUID;

public interface UserService {
    User findById(UUID id);

    User findByEmail(String email);

    User findByIdNumber(String idNumber);

    User create(String idNumber, String firstName, String lastName, String email, String mobile, String passwordHash);

    User update(User user);
}
