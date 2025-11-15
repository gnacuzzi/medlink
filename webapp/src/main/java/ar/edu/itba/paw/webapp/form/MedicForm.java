package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;

import javax.validation.constraints.*;

import ar.edu.itba.paw.webapp.constraints.UniqueEmail;
import ar.edu.itba.paw.webapp.constraints.UniqueIdNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueLicenseNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueMobile;
import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;
import org.springframework.format.annotation.DateTimeFormat;

@PasswordsMatch(message = "{validation.passwordsMatch}",
        passwordField = "password",
        passwordConfirmField = "confirmPassword")
public class MedicForm {
    @UniqueIdNumber
    @Size(max = 8, message = "{patientForm.idNumber.tooLong}")
    @NotBlank(message = "{patientForm.idNumber.required}")
    private String idNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64, message = "{patientForm.firstName.tooLong}")
    private String firstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64, message = "{patientForm.lastName.tooLong}")
    private String lastName;

    @NotNull(message = "{patientForm.dateOfBirth.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "{medicForm.dateOfBirth.invalid}")
    private LocalDate dateOfBirth; // ISO-8601 format (YYYY-MM-DD)

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    @UniqueEmail
    private String email;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{patientForm.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobile
    private String mobile;

    @Size(max = 50, message = "{medicForm.specialty.tooLong}")
    private String specialty;

    @Size(max = 50, message = "{medicForm.licenseNumber.tooLong}")
    @UniqueLicenseNumber
    private String licenseNumber;

    @NotBlank(message = "{patientForm.password.required}")
    private String password;

    @NotBlank(message = "{patientForm.password.required}")
    private String confirmPassword;

    @Size(max = 128, message = "{officeForm.address.tooLong}")
    @NotBlank(message = "{officeForm.address.required}")
    private String address;

    @NotBlank(message = "{officeForm.city.required}")
    @Size(max = 64, message = "{officeForm.city.tooLong}")
    private String city;

    @NotBlank(message = "{officeForm.postalCode.required}")
    @Pattern(regexp = "^[1-9][0-9]{3}$", message = "{officeForm.postalCode.invalid}")
    private String postalCode;

    @NotBlank(message = "{officeForm.country.required}")
    @Size(max = 64, message = "{officeForm.country.tooLong}")
    private String country;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

}
