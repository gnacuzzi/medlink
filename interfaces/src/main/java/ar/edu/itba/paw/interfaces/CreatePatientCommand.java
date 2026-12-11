package ar.edu.itba.paw.interfaces;

import java.time.LocalDate;

public final class CreatePatientCommand {
    private final String idNumber, firstName, lastName, email, mobile;
    private final String coverageName, coveragePlan, affiliateNumber, password, locale;
    private final LocalDate dateOfBirth;

    public CreatePatientCommand(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                                String email, String mobile, String coverageName, String coveragePlan,
                                String affiliateNumber, String password, String locale) {
        this.idNumber = idNumber; this.firstName = firstName; this.lastName = lastName;
        this.dateOfBirth = dateOfBirth; this.email = email; this.mobile = mobile;
        this.coverageName = coverageName; this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber; this.password = password; this.locale = locale;
    }
    public String getIdNumber() { return idNumber; } public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; } public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmail() { return email; } public String getMobile() { return mobile; }
    public String getCoverageName() { return coverageName; } public String getCoveragePlan() { return coveragePlan; }
    public String getAffiliateNumber() { return affiliateNumber; } public String getPassword() { return password; }
    public String getLocale() { return locale; }
}
