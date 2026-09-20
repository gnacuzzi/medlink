package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public final class UpdatePatientCommand {
    private final UUID patientId;
    private final String firstName, lastName, email, mobile, locale;
    private final String coverageName, coveragePlan, affiliateNumber;

    public UpdatePatientCommand(UUID patientId, String firstName, String lastName, String email, String mobile,
                                String locale, String coverageName, String coveragePlan, String affiliateNumber) {
        this.patientId = patientId; this.firstName = firstName; this.lastName = lastName; this.email = email;
        this.mobile = mobile; this.locale = locale; this.coverageName = coverageName;
        this.coveragePlan = coveragePlan; this.affiliateNumber = affiliateNumber;
    }
    public UUID getPatientId() { return patientId; } public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; } public String getEmail() { return email; }
    public String getMobile() { return mobile; } public String getLocale() { return locale; }
    public String getCoverageName() { return coverageName; } public String getCoveragePlan() { return coveragePlan; }
    public String getAffiliateNumber() { return affiliateNumber; }
}
