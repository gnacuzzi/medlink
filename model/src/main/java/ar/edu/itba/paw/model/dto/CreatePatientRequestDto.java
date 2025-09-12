package ar.edu.itba.paw.model.dto;

import java.util.UUID;

public record CreatePatientRequestDto(
        UUID userId,
        String coverageName,
        String coveragePlan,
        String affiliateNumber) {

    public CreatePatientRequestDto {
        if (affiliateNumber != null)
            affiliateNumber = affiliateNumber.trim();
    }

}
