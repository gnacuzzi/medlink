package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.constraints.UniqueAffiliateNumberUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueEmailUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueMobileUpdate;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class PatientProfileForm {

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

    @NotBlank(message = "{validation.coverageName.required}")
    @Size(max = 100, message = "{validation.coverageName.size}")
    private String coverageName;

    @NotBlank(message = "{validation.coveragePlan.required}")
    @Size(max = 100, message = "{validation.coveragePlan.size}")
    private String coveragePlan;

    @NotBlank(message = "{validation.affiliateNumber.required}")
    @Size(max = 50, message = "{validation.affiliateNumber.size}")
    @UniqueAffiliateNumberUpdate(message = "{validation.affiliateNumber.already.exists}")
    private String affiliateNumber;

    @NotBlank(message = "{validation.locale.required}")
    @Pattern(regexp = "^(es|en)$", message = "{validation.locale.invalid}")
    private String locale;

    // Default constructor
    public PatientProfileForm() {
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

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }
}
