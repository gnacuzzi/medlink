package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;

import java.util.List;
import java.util.UUID;

public interface UserDao {
    User findById(UUID id);

    List<User> findAll(String email, String idNumber);

    /*
     * Crea un usuario a partir de los campos obligatorios (idNumber, firstName, lastName, dateOfBirth, email, mobile, passwordHash)
     */
    User create(User user);
    // ASK: Mismo que patient...finjo demencia con el id?

    /*
     * Actualiza un usuario existente
     */
    User update(User user);
    // ASK: Mismo que patient...finjo demencia con el id?

    User delete(UUID id);

    User findByEmail(String email);
    User findByIdNumber(String idNumber);
    User findByMobile(String mobile);
}
