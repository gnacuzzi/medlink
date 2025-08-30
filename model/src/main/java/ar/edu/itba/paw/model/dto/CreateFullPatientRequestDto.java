package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public class CreateFullPatientRequestDto {
    private String idNumber;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth; // ISO-8601 format (YYYY-MM-DD)
    private String email;
    private String mobile;
    private String passwordHash;
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;

    public CreateFullPatientRequestDto() {
    }

    public CreateFullPatientRequestDto(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                                       String email, String mobile, String passwordHash, String coverageName,
                                       String coveragePlan, String affiliateNumber) {
        this.idNumber = idNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.mobile = mobile;
        this.passwordHash = passwordHash;
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber;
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

    public String getPassword() {
        return passwordHash;
    }

    public void setPassword(String passwordHash) {
        this.passwordHash = passwordHash;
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

    
}
