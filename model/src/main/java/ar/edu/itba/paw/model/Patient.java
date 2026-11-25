package ar.edu.itba.paw.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
//@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS) //no estoy 100% seguro si esto va
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "coverage_name", nullable = false, length = 255)
    private String coverageName;

    @Column(name = "coverage_plan", nullable = false, length = 255)
    private String coveragePlan;

    @Column(name = "affiliate_number", nullable = false, unique = true, length = 50)
    private String affiliateNumber;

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ResourceRevision.next(updatedAt);
    }

    // Default constructor
    public Patient() {
    }

    public Patient(UUID id) {
        this.id = id;
    }

    // Constructor with required fields
    public Patient(User user, String coverageName, String coveragePlan, String affiliateNumber) {
        this.user = user;
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCoverageName() {
        return coverageName;
    }

    public void setCoverageName(String coverageName) {
        this.coverageName = coverageName;
    }

    public String getCoveragePlan() {
        return coveragePlan;
    }

    public void setCoveragePlan(String coveragePlan) {
        this.coveragePlan = coveragePlan;
    }

    public String getAffiliateNumber() {
        return affiliateNumber;
    }

    public void setAffiliateNumber(String affiliateNumber) {
        this.affiliateNumber = affiliateNumber;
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

    // Delegate methods to User for JSP access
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
}
