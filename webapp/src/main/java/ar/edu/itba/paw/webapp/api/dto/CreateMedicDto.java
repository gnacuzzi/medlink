package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;
import ar.edu.itba.paw.webapp.constraints.UniqueEmail;
import ar.edu.itba.paw.webapp.constraints.UniqueIdNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueLicenseNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueMobile;
import javax.validation.constraints.Email;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;

@PasswordsMatch(passwordConfirmField = "repeatPassword", message = "Passwords must match")
public class CreateMedicDto {

    @NotBlank(message = "{patientForm.idNumber.required}")
    @Size(max = 8, message = "{patientForm.idNumber.tooLong}")
    @UniqueIdNumber
    private String idNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64, message = "{patientForm.firstName.tooLong}")
    private String firstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64, message = "{patientForm.lastName.tooLong}")
    private String lastName;

    @NotNull(message = "{patientForm.dateOfBirth.required}")
    @PastOrPresent(message = "{medicForm.dateOfBirth.invalid}")
    private LocalDate dateOfBirth;

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    @UniqueEmail
    private String email;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{patientForm.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobile
    private String mobile;

    @NotBlank(message = "{validation.specialty.required}")
    @Size(max = 50, message = "{medicForm.specialty.tooLong}")
    private String specialty;

    @NotBlank(message = "{validation.licenseNumber.required}")
    @Size(max = 50, message = "{medicForm.licenseNumber.tooLong}")
    @UniqueLicenseNumber
    private String licenseNumber;

    @NotBlank(message = "{patientForm.password.required}")
    private String password;

    private String repeatPassword;

    private String name;

    @NotBlank(message = "{officeForm.address.required}")
    @Size(max = 128, message = "{officeForm.address.tooLong}")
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

    private Integer appointmentDurationMinutes;

    @DecimalMin("0")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal appointmentPrice;

    @Size(max = 20)
    private List<@NotBlank @Size(max = 100) String> acceptedCoverageNames;

    public BigDecimal getAppointmentPrice() {
        return appointmentPrice;
    }

    public void setAppointmentPrice(final BigDecimal appointmentPrice) {
        this.appointmentPrice = appointmentPrice;
    }

    public List<String> getAcceptedCoverageNames() {
        return acceptedCoverageNames;
    }

    public void setAcceptedCoverageNames(final List<String> acceptedCoverageNames) {
        this.acceptedCoverageNames = acceptedCoverageNames;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(final String idNumber) {
        this.idNumber = idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(final LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(final String specialty) {
        this.specialty = specialty;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(final String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(final String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(final String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(final String country) {
        this.country = country;
    }

    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }

    public void setAppointmentDurationMinutes(final Integer appointmentDurationMinutes) {
        this.appointmentDurationMinutes = appointmentDurationMinutes;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public void setRepeatPassword(final String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

}
