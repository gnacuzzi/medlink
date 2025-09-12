package ar.edu.itba.paw.model.dto;

public record UpdateMedicRequestDto(
        String licenseNumber,
        String specialty) {

    public UpdateMedicRequestDto {
        if (licenseNumber != null)
            licenseNumber = licenseNumber.trim();
        if (specialty != null)
            specialty = specialty.trim();
    }
}
