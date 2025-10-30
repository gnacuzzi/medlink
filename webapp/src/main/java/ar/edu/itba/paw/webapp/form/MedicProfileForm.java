package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.constraints.UniqueEmailUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueLicenseNumberUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueMobileUpdate;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class MedicProfileForm {

    @NotBlank(message = "{validation.firstName.required}")
    @Size(max = 50, message = "{validation.firstName.size}")
    private String firstName;

    @NotBlank(message = "{validation.lastName.required}")
    @Size(max = 50, message = "{validation.lastName.size}")
    private String lastName;

    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 100, message = "{validation.email.size}")
    @UniqueEmailUpdate(message = "{validation.email.already.exists}")
    private String email;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{validation.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobileUpdate(message = "{validation.mobile.already.exists}")
    private String mobile;

    @NotBlank(message = "{validation.specialty.required}")
    @Size(max = 100, message = "{validation.specialty.size}")
    private String specialty;

    @NotBlank(message = "{validation.licenseNumber.required}")
    @Size(max = 50, message = "{validation.licenseNumber.size}")
    @UniqueLicenseNumberUpdate(message = "{validation.licenseNumber.already.exists}")
    private String licenseNumber;

    @NotBlank(message = "{validation.address.required}")
    @Size(max = 200, message = "{validation.address.size}")
    private String address;

    @NotBlank(message = "{validation.city.required}")
    @Size(max = 100, message = "{validation.city.size}")
    private String city;

    @NotBlank(message = "{validation.postalCode.required}")
    @Pattern(regexp = "^[1-9][0-9]{3}$", message = "{validation.postalCode.invalid}")
    private String postalCode;

    @NotBlank(message = "{validation.country.required}")
    @Size(max = 100, message = "{validation.country.size}")
    private String country;

    @NotBlank(message = "{validation.appointmentDuration.required}")
    @Pattern(regexp = "^[1-9][0-9]*$", message = "{validation.appointmentDuration.invalid}")
    private String appointmentDuration;

    @NotBlank(message = "{validation.locale.required}")
    @Pattern(regexp = "^(es|en)$", message = "{validation.locale.invalid}")
    private String locale;

    // Default constructor
    public MedicProfileForm() {
    }

    // Getters and Setters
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

    public String getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(String appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }
}
