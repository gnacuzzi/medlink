package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;

import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

public class MedicForm {
    private String idNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64)
    private String firstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64)
    private String lastName;

    @NotNull(message = "{patientForm.dateOfBirth.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "{medicForm.dateOfBirth.invalid}")
    private LocalDate dateOfBirth; // ISO-8601 format (YYYY-MM-DD)

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    private String email;

    @Pattern(regexp = "\\d{8,15}", message = "{patientForm.mobile.invalid}")
    private String mobile;

    @Size(max = 50, message = "{medicForm.specialty.tooLong}")
    private String specialty;

    @Size(max = 50, message = "{medicForm.licenseNumber.tooLong}")
    private String licenseNumber;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

}
