package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public record CreateUserRequestDto(
        String idNumber,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String email,
        String mobile) {

    public CreateUserRequestDto {
        if (idNumber != null)
            idNumber = idNumber.trim();
        if (email != null)
            email = email.trim();
        if (mobile != null)
            mobile = mobile.trim();
    }
}
