package ar.edu.itba.paw.webapp.api.dto;

public class UpdatePatientDto {

    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String locale;
    private String coverageName;
    private String coveragePlan;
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
