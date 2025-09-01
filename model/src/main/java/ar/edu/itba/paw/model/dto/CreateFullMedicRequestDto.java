package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public class CreateFullMedicRequestDto {
    private String idNumber;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth; // ISO-8601 format (YYYY-MM-DD)
    private String email;
    private String mobile;
    private String licenseNumber;
    private String specialty;

    public CreateFullMedicRequestDto() {
    }

    public CreateFullMedicRequestDto(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
            String email, String mobile, String licenseNumber, String specialty) {
        this.idNumber = idNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.mobile = mobile;
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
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
