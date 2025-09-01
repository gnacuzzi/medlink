package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;

import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

public class MedicalRequestForm {
    // Medic fields
    private String medicIdNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64)
    private String medicFirstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64)
    private String medicLastName;

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    private String medicEmail;

    @Pattern(regexp = "\\d{8,15}", message = "{patientForm.mobile.invalid}")
    private String medicMobile;

    @Size(max = 50, message = "{medicForm.specialty.tooLong}")
    private String medicSpecialty;

    @Size(max = 50, message = "{medicForm.licenseNumber.tooLong}")
    private String medicLicenseNumber;

    // Patient fields
    private String patientIdNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64)
    private String patientFirstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64)
    private String patientLastName;

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    private String patientEmail;

    @Pattern(regexp = "\\d{8,15}", message = "{patientForm.mobile.invalid}")
    private String patientMobile;

    @Size(max = 255, message = "{patientForm.coverageName.tooLong}")
    private String patientCoverageName;

    @Size(max = 255, message = "{patientForm.coveragePlan.tooLong}")
    private String patientCoveragePlan;

    @Size(max = 50, message = "{patientForm.affiliateNumber.tooLong}")
    private String patientAffiliateNumber;

    // Getters and setters for medic fields
    public String getMedicIdNumber() {
        return medicIdNumber;
    }

    public void setMedicIdNumber(String medicIdNumber) {
        this.medicIdNumber = medicIdNumber;
    }

    public String getMedicFirstName() {
        return medicFirstName;
    }

    public void setMedicFirstName(String medicFirstName) {
        this.medicFirstName = medicFirstName;
    }

    public String getMedicLastName() {
        return medicLastName;
    }

    public void setMedicLastName(String medicLastName) {
        this.medicLastName = medicLastName;
    }

    public String getMedicEmail() {
        return medicEmail;
    }

    public void setMedicEmail(String medicEmail) {
        this.medicEmail = medicEmail;
    }

    public String getMedicMobile() {
        return medicMobile;
    }

    public void setMedicMobile(String medicMobile) {
        this.medicMobile = medicMobile;
    }

    public String getMedicSpecialty() {
        return medicSpecialty;
    }

    public void setMedicSpecialty(String medicSpecialty) {
        this.medicSpecialty = medicSpecialty;
    }

    public String getMedicLicenseNumber() {
        return medicLicenseNumber;
    }

    public void setMedicLicenseNumber(String medicLicenseNumber) {
        this.medicLicenseNumber = medicLicenseNumber;
    }

    // Getters and setters for patient fields
    public String getPatientIdNumber() {
        return patientIdNumber;
    }

    public void setPatientIdNumber(String patientIdNumber) {
        this.patientIdNumber = patientIdNumber;
    }

    public String getPatientFirstName() {
        return patientFirstName;
    }

    public void setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
    }

    public String getPatientLastName() {
        return patientLastName;
    }

    public void setPatientLastName(String patientLastName) {
        this.patientLastName = patientLastName;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public void setPatientEmail(String patientEmail) {
        this.patientEmail = patientEmail;
    }

    public String getPatientMobile() {
        return patientMobile;
    }

    public void setPatientMobile(String patientMobile) {
        this.patientMobile = patientMobile;
    }

    public String getPatientCoverageName() {
        return patientCoverageName;
    }

    public void setPatientCoverageName(String patientCoverageName) {
        this.patientCoverageName = patientCoverageName;
    }

    public String getPatientCoveragePlan() {
        return patientCoveragePlan;
    }

    public void setPatientCoveragePlan(String patientCoveragePlan) {
        this.patientCoveragePlan = patientCoveragePlan;
    }

    public String getPatientAffiliateNumber() {
        return patientAffiliateNumber;
    }

    public void setPatientAffiliateNumber(String patientAffiliateNumber) {
        this.patientAffiliateNumber = patientAffiliateNumber;
    }
}
