package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserDto findById(UUID id);

    List<UserDto> findAll(String email, String idNumber, String mobile);

    UserDto create(CreateUserRequestDto createUserRequestDto);

    UserDto update(UUID id, UpdateUserRequestDto updateUserRequestDto);

    void delete(UUID id);
}
