package ar.edu.itba.paw.model.dto;

public class UpdateMedicRequestDto {
    private String licenseNumber;
    private String specialty;

    public UpdateMedicRequestDto() {
    }

    public UpdateMedicRequestDto(String licenseNumber, String specialty) {
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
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
