package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.util.List;
import java.util.UUID;

public interface UserDao {
    User findById(UUID id);

    List<User> findAll(String email, String idNumber, String mobile);

    User create(User user);

    User update(User user);

    User delete(UUID id);
}
