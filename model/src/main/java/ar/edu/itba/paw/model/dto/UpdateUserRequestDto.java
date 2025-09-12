package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public record UpdateUserRequestDto(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String email,
        String mobile) {

    public UpdateUserRequestDto {
        if (email != null)
            email = email.trim();
        if (mobile != null)
            mobile = mobile.trim();
    }
}
