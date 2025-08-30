package ar.edu.itba.paw.model.dto;

import java.util.UUID;

public class CreatePatientRequestDto {
    private UUID userId;
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;

    public CreatePatientRequestDto() {
    }

    public CreatePatientRequestDto(UUID userId, String coverageName, String coveragePlan, String affiliateNumber) {
        this.userId = userId;
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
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
