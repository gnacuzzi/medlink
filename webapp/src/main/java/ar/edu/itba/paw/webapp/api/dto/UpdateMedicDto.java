package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public class UpdateMedicDto {

    @Size(max = 50, message = "{validation.firstName.size}")
    private String firstName;
    @Size(max = 50, message = "{validation.lastName.size}")
    private String lastName;
    @Email(message = "{validation.email.invalid}")
    @Size(max = 100, message = "{validation.email.size}")
    private String email;
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{validation.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    private String mobile;
    @Pattern(regexp = "^(es|en)$", message = "{validation.locale.invalid}")
    private String locale;
    @Size(max = 100, message = "{validation.specialty.size}")
    private String specialty;
    @Size(max = 50, message = "{validation.licenseNumber.size}")
    private String licenseNumber;
    @Size(max = 200, message = "{validation.name.size}")
    private String name;
    @Size(max = 200, message = "{validation.address.size}")
    private String address;
    @Size(max = 100, message = "{validation.city.size}")
    private String city;
    @Pattern(regexp = "^[1-9][0-9]{3}$", message = "{validation.postalCode.invalid}")
    private String postalCode;
    @Size(max = 100, message = "{validation.country.size}")
    private String country;
    @Min(value = 1, message = "Appointment duration must be at least 1 minute")
    @Max(value = 1439, message = "Appointment duration must be less than a day")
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

    public String getLocale() {
        return locale;
    }

    public void setLocale(final String locale) {
        this.locale = locale;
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
}
