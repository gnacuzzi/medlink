package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.UniqueAffiliateNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueEmail;
import ar.edu.itba.paw.webapp.constraints.UniqueIdNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueMobile;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class CreatePatientDto {

    @NotBlank
    @UniqueIdNumber
    private String idNumber;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    private String dateOfBirth;

    @NotBlank
    @Email
    @UniqueEmail
    private String email;

    @NotBlank
    @UniqueMobile
    private String mobile;

    @NotBlank
    private String coverageName;

    @NotBlank
    private String coveragePlan;

    @NotBlank
    @UniqueAffiliateNumber
    private String affiliateNumber;

    @NotBlank
    private String password;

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

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(final String dateOfBirth) {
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

    public String getCoverageName() {
        return coverageName;
    }

    public void setCoverageName(final String coverageName) {
        this.coverageName = coverageName;
    }

    public String getCoveragePlan() {
        return coveragePlan;
    }

    public void setCoveragePlan(final String coveragePlan) {
        this.coveragePlan = coveragePlan;
    }

    public String getAffiliateNumber() {
        return affiliateNumber;
    }

    public void setAffiliateNumber(final String affiliateNumber) {
        this.affiliateNumber = affiliateNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }
}
