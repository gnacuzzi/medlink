package ar.edu.itba.paw.interfaces;

import java.util.UUID;
import java.math.BigDecimal;
import java.util.List;

public final class UpdateMedicCommand {
    private final UUID medicId;
    private final String firstName, lastName, email, mobile, locale, specialty, licenseNumber;
    private final String name, address, city, postalCode, country;
    private final Integer appointmentDurationMinutes;
    private final BigDecimal appointmentPrice;
    private final List<String> acceptedCoverageNames;

    public UpdateMedicCommand(UUID medicId, String firstName, String lastName, String email, String mobile,
                              String locale, String specialty, String licenseNumber, String name, String address,
                              String city, String postalCode, String country, Integer appointmentDurationMinutes) {
        this(medicId, firstName, lastName, email, mobile, locale, specialty, licenseNumber, name, address,
                city, postalCode, country, appointmentDurationMinutes, null, null);
    }

    public UpdateMedicCommand(UUID medicId, String firstName, String lastName, String email, String mobile,
                              String locale, String specialty, String licenseNumber, String name, String address,
                              String city, String postalCode, String country, Integer appointmentDurationMinutes,
                              BigDecimal appointmentPrice, List<String> acceptedCoverageNames) {
        this.medicId = medicId; this.firstName = firstName; this.lastName = lastName; this.email = email;
        this.mobile = mobile; this.locale = locale; this.specialty = specialty; this.licenseNumber = licenseNumber;
        this.name = name; this.address = address; this.city = city; this.postalCode = postalCode;
        this.country = country; this.appointmentDurationMinutes = appointmentDurationMinutes;
        this.appointmentPrice = appointmentPrice;
        this.acceptedCoverageNames = acceptedCoverageNames;
    }
    public UUID getMedicId() { return medicId; } public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; } public String getEmail() { return email; }
    public String getMobile() { return mobile; } public String getLocale() { return locale; }
    public String getSpecialty() { return specialty; } public String getLicenseNumber() { return licenseNumber; }
    public String getName() { return name; } public String getAddress() { return address; }
    public String getCity() { return city; } public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; } public Integer getAppointmentDurationMinutes() { return appointmentDurationMinutes; }
    public BigDecimal getAppointmentPrice() { return appointmentPrice; }
    public List<String> getAcceptedCoverageNames() { return acceptedCoverageNames; }
}
