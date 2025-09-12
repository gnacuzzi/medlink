package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    User findById(UUID id);

    List<User> findAll(String email, String idNumber, String mobile);

    User create(CreateUserRequestDto createUserRequestDto);

    User update(UUID id, UpdateUserRequestDto updateUserRequestDto);

    void delete(UUID id);
}
