package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserDao {
    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByIdNumber(String idNumber);

    boolean isPatient(UUID id);

    boolean isMedic(UUID id);

    User create(User user);

    User update(User user);

    User delete(UUID id);

    void updatePasswordHash(UUID userId, String newHash);

    boolean isEmailTaken(String email, UUID excludeUserId);

    boolean isMobileTaken(String mobile, UUID excludeUserId);

    boolean isIdNumberTaken(String idNumber, UUID excludeUserId);

}
