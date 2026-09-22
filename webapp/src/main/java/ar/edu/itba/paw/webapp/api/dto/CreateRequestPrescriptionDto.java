package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CreateRequestPrescriptionDto {

    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotBlank
    @Pattern(regexp = UUID_PATTERN, message = "Invalid prescription id")
    private String oldPrescriptionId;

    @NotBlank
    @Size(max = 2000)
    private String patientReason;

    public String getOldPrescriptionId() {
        return oldPrescriptionId;
    }

    public void setOldPrescriptionId(final String oldPrescriptionId) {
        this.oldPrescriptionId = oldPrescriptionId;
    }

    public String getPatientReason() {
        return patientReason;
    }

    public void setPatientReason(final String patientReason) {
        this.patientReason = patientReason;
    }
}
