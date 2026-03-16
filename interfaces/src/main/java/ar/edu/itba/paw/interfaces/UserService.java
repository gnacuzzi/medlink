package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
        Optional<User> findById(UUID id);

        Optional<User> findByEmail(String email);

        Optional<User> findByIdNumber(String idNumber);

        boolean isPatient(UUID id);

        boolean isMedic(UUID id);

        User create(String idNumber, String firstName, String lastName, LocalDate dateOfBirth, String email,
                        String mobile, String password, String locale);

        User update(UUID id, String firstName, String lastName, LocalDate dateOfBirth, String email, String mobile,
                        String locale);

        boolean isEmailInUse(String email, UUID excludeUserId);

        boolean isMobileInUse(String mobile, UUID excludeUserId);

        boolean isIdNumberInUse(String idNumber, UUID excludeUserId);

        void delete(UUID id);
}
