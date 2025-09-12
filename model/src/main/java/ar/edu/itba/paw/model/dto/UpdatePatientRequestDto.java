package ar.edu.itba.paw.model.dto;

public record UpdatePatientRequestDto(
        String coverageName,
        String coveragePlan,
        String affiliateNumber) {

    public UpdatePatientRequestDto {
        if (affiliateNumber != null)
            affiliateNumber = affiliateNumber.trim();
    }
}
