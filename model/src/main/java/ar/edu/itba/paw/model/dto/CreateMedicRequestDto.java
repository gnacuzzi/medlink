package ar.edu.itba.paw.model.dto;

import java.util.UUID;

public class CreateMedicRequestDto {
    private UUID userId;
    private String licenseNumber;
    private String specialty;

    public CreateMedicRequestDto() {
    }

    public CreateMedicRequestDto(UUID userId, String licenseNumber, String specialty) {
        this.userId = userId;
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

}
