package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;

import javax.validation.constraints.*;

import ar.edu.itba.paw.webapp.constraints.UniqueAffiliateNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueEmail;
import ar.edu.itba.paw.webapp.constraints.UniqueIdNumber;
import ar.edu.itba.paw.webapp.constraints.UniqueMobile;
import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;
import org.springframework.format.annotation.DateTimeFormat;

@PasswordsMatch(message = "{validation.passwordsMatch}",
        passwordField = "password",
        passwordConfirmField = "confirmPassword")
public class PatientForm {

    @UniqueIdNumber
    @Size(max = 8, message = "{patientForm.idNumber.tooLong}")
    @NotBlank(message = "{patientForm.idNumber.required}")
    private String idNumber;

    @NotBlank(message = "{patientForm.firstName.required}")
    @Size(max = 64, message = "{patientForm.firstName.tooLong}")
    private String firstName;

    @NotBlank(message = "{patientForm.lastName.required}")
    @Size(max = 64, message = "{patientForm.lastName.tooLong}")
    private String lastName;

    @NotNull(message = "{patientForm.dateOfBirth.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "{patientForm.dateOfBirth.invalid}")
    private LocalDate dateOfBirth; // ISO-8601 format (YYYY-MM-DD)

    @NotBlank(message = "{patientForm.email.required}")
    @Email(message = "{patientForm.email.invalid}")
    @UniqueEmail
    private String email;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{validation.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobile
    private String mobile;

    @Size(max = 255, message = "{patientForm.coverageName.tooLong}")
    private String coverageName;

    @Size(max = 255, message = "{patientForm.coveragePlan.tooLong}")
    private String coveragePlan;

    @Size(max = 50, message = "{patientForm.affiliateNumber.tooLong}")
    @UniqueAffiliateNumber
    private String affiliateNumber;

    @NotBlank(message = "{patientForm.password.required}")
    private String password;

    @NotBlank(message = "{patientForm.password.required}")
    private String confirmPassword;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

}
