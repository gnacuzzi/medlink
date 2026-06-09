package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.UniqueAffiliateNumberUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueEmailUpdate;
import ar.edu.itba.paw.webapp.constraints.UniqueMobileUpdate;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UpdatePatientDto {

    @Size(max = 50, message = "{validation.firstName.size}")
    private String firstName;
    @Size(max = 50, message = "{validation.lastName.size}")
    private String lastName;
    @Email(message = "{validation.email.invalid}")
    @Size(max = 100, message = "{validation.email.size}")
    @UniqueEmailUpdate(message = "{validation.email.already.exists}")
    private String email;
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "{validation.mobile.invalid}")
    @Size(max = 20, message = "{validation.mobile.size}")
    @UniqueMobileUpdate(message = "{validation.mobile.already.exists}")
    private String mobile;
    @Pattern(regexp = "^(es|en)$", message = "{validation.locale.invalid}")
    private String locale;
    @Size(max = 100, message = "{validation.coverageName.size}")
    private String coverageName;
    @Size(max = 100, message = "{validation.coveragePlan.size}")
    private String coveragePlan;
    @Size(max = 50, message = "{validation.affiliateNumber.size}")
    @UniqueAffiliateNumberUpdate(message = "{validation.affiliateNumber.already.exists}")
    private String affiliateNumber;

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

    public String getLocale() {
        return locale;
    }

    public void setLocale(final String locale) {
        this.locale = locale;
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
}
