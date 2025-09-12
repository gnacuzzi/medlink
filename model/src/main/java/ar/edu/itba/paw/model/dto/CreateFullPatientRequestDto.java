package ar.edu.itba.paw.model.dto;

import java.time.LocalDate;

public record CreateFullPatientRequestDto(
    String idNumber,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    String email,
    String mobile,
    String coverageName,
    String coveragePlan,
    String affiliateNumber
) {
    public CreateFullPatientRequestDto {
        if (email != null) email = email.trim();
        if (mobile != null) mobile = mobile.trim();
        if (idNumber != null) idNumber = idNumber.trim();
    }
}
