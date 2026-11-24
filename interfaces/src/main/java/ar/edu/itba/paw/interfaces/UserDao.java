package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    Optional<User> findById(UUID id);

    List<User> findAll(String email, String idNumber, String mobile);

    boolean isPatient(UUID id);

    boolean isMedic(UUID id);

    User create(User user);

    User update(User user);

    User delete(UUID id);

    void updatePasswordHash(UUID userId, String newHash);

    Optional<User> findByEmail(String email);

    boolean isEmailTaken(String email, UUID excludeUserId);

    boolean isMobileTaken(String mobile, UUID excludeUserId);

}
