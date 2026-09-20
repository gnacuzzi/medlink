package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;
import ar.edu.itba.paw.webapp.constraints.UniqueAffiliateNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueEmail;
import ar.edu.itba.paw.webapp.constraints.UniqueIdNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueMobile;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

@PasswordsMatch(passwordConfirmField = "repeatPassword", message = "Passwords must match")
public class CreatePatientDto {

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
    @PastOrPresent(message = "{patientForm.dateOfBirth.invalid}")
    private LocalDate dateOfBirth;

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    @UniqueEmail
    private String email;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{validation.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobile
    private String mobile;

    @NotBlank(message = "{validation.coverageName.required}")
    @Size(max = 255, message = "{patientForm.coverageName.tooLong}")
    private String coverageName;

    @NotBlank(message = "{validation.coveragePlan.required}")
    @Size(max = 255, message = "{patientForm.coveragePlan.tooLong}")
    private String coveragePlan;

    @NotBlank(message = "{validation.affiliateNumber.required}")
    @Size(max = 50, message = "{patientForm.affiliateNumber.tooLong}")
    @UniqueAffiliateNumber
    private String affiliateNumber;

    @NotBlank(message = "{patientForm.password.required}")
    private String password;

    private String repeatPassword;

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

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public void setRepeatPassword(final String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

}
