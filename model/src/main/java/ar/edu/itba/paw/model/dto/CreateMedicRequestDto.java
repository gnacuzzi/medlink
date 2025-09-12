package ar.edu.itba.paw.model.dto;

import java.util.UUID;

public record CreateMedicRequestDto(
        UUID userId,
        String licenseNumber,
        String specialty) {

    public CreateMedicRequestDto {
        if (licenseNumber != null)
            licenseNumber = licenseNumber.trim();
        if (specialty != null)
            specialty = specialty.trim();
    }
}
