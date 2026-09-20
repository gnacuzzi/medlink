package ar.edu.itba.paw.interfaces;

import java.time.LocalDate;

public final class CreateMedicCommand {
    private final String idNumber, firstName, lastName, email, mobile, licenseNumber, specialty;
    private final String password, name, address, city, postalCode, country, locale;
    private final LocalDate dateOfBirth;
    private final Integer appointmentDurationMinutes;

    public CreateMedicCommand(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                              String email, String mobile, String licenseNumber, String specialty,
                              String password, String name, String address, String city, String postalCode,
                              String country, String locale, Integer appointmentDurationMinutes) {
        this.idNumber = idNumber; this.firstName = firstName; this.lastName = lastName;
        this.dateOfBirth = dateOfBirth; this.email = email; this.mobile = mobile;
        this.licenseNumber = licenseNumber; this.specialty = specialty; this.password = password;
        this.name = name; this.address = address; this.city = city; this.postalCode = postalCode;
        this.country = country; this.locale = locale; this.appointmentDurationMinutes = appointmentDurationMinutes;
    }
    public String getIdNumber() { return idNumber; } public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; } public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmail() { return email; } public String getMobile() { return mobile; }
    public String getLicenseNumber() { return licenseNumber; } public String getSpecialty() { return specialty; }
    public String getPassword() { return password; } public String getName() { return name; }
    public String getAddress() { return address; } public String getCity() { return city; }
    public String getPostalCode() { return postalCode; } public String getCountry() { return country; }
    public String getLocale() { return locale; } public Integer getAppointmentDurationMinutes() { return appointmentDurationMinutes; }
}
