package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserDto findById(UUID id);

    List<UserDto> findAll(String email, String idNumber);

    // TODO: Refactorear estos metodos en la implementacion para que usen los DTOs
    /*
     * Crea un usuario a partir de los campos obligatorios (idNumber, firstName, lastName, email, mobile, passwordHash)
     */
    UserDto create(CreateUserRequestDto createUserRequestDto);

    /*
     * Actualiza un usuario existente
     */
    UserDto update(UUID id, UpdateUserRequestDto updateUserRequestDto);

    void delete(UUID id);

    UserDto findByEmail(String email);
    UserDto findByIdNumber(String idNumber);

    UserDto findByMobile(String mobile);
}
