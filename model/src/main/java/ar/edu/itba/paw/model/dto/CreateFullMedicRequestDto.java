package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public record CreateFullMedicRequestDto(
        String idNumber,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String email,
        String mobile,
        String licenseNumber,
        String specialty) {

    public CreateFullMedicRequestDto {
        if (idNumber != null)
            idNumber = idNumber.trim();
        if (email != null)
            email = email.trim();
        if (mobile != null)
            mobile = mobile.trim();
        if (licenseNumber != null)
            licenseNumber = licenseNumber.trim();
        if (specialty != null)
            specialty = specialty.trim();
    }
}
