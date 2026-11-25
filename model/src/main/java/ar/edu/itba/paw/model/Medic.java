package ar.edu.itba.paw.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
//@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS) //no estoy 100% seguro si esto va
@Table(name = "medics")
public class Medic {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(nullable = false, length = 50)
    private String specialty;

    // Campos de oficina
    @Column(length = 64)
    private String name;

    @Column(length = 128)
    private String address;

    @Column(length = 64)
    private String city;

    @Column(name = "postal_code", length = 10)
    private String postalCode;

    @Column(length = 64)
    private String country;

    @Column(name = "appointment_duration", nullable = false)
    private LocalTime appointmentDuration; // Duración de cada turno

    @Column(name="appointment_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal appointmentPrice;

    @ElementCollection
    @CollectionTable(name = "medic_accepted_coverages", joinColumns = @JoinColumn(name = "medic_id", nullable = false))
    @Column(name = "coverage_name", nullable = false, length = 100)
    private Set<String> acceptedCoverageNames = new HashSet<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (appointmentDuration == null) {
            appointmentDuration = LocalTime.of(0, 30); 
        }
        if (appointmentPrice == null) {
            appointmentPrice = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ResourceRevision.next(updatedAt);
    }


    // Default constructor
    public Medic() {
    }

    public Medic(UUID id) {
        this.id = id;
    }

    // Constructor with required fields
    public Medic(User user, String licenseNumber, String specialty) {
        this.user = user;
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
        this.appointmentDuration = LocalTime.of(0, 30); // 30 minutos por defecto
        this.appointmentPrice = BigDecimal.ZERO;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LocalTime getAppointmentDuration() {
        return appointmentDuration;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Getters y setters para campos de oficina
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAppointmentDuration(LocalTime appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }

    // Delegate methods to User for consistency
    public String getFirstName() {
        return user != null ? user.getFirstName() : null;
    }

    public String getLastName() {
        return user != null ? user.getLastName() : null;
    }

    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }

    public String getMobile() {
        return user != null ? user.getMobile() : null;
    }

    public String getIdNumber() {
        return user != null ? user.getIdNumber() : null;
    }

    public java.time.LocalDate getDateOfBirth() {
        return user != null ? user.getDateOfBirth() : null;
    }

    public Integer getAge() {
        if (user == null || user.getDateOfBirth() == null) {
            return null;
        }
        return java.time.Period.between(user.getDateOfBirth(), java.time.LocalDate.now()).getYears();
    }

    public BigDecimal getAppointmentPrice() {
        return appointmentPrice;
    }

    public void setAppointmentPrice(BigDecimal appointmentPrice) {
        this.appointmentPrice = appointmentPrice;
    }

    public Set<String> getAcceptedCoverageNames() {
        return Set.copyOf(acceptedCoverageNames);
    }

    public void replaceAcceptedCoverageNames(Set<String> names) {
        acceptedCoverageNames.clear();
        acceptedCoverageNames.addAll(names);
    }
}
