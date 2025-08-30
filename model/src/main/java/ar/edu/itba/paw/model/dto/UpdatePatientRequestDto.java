package ar.edu.itba.paw.model.dto;

public class UpdatePatientRequestDto {
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;

    public UpdatePatientRequestDto() {
    }

    public UpdatePatientRequestDto(String coverageName, String coveragePlan, String affiliateNumber) {
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber;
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
