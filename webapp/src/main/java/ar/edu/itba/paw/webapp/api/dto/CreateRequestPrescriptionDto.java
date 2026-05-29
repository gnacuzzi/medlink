package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class CreateRequestPrescriptionDto {

    @NotNull
    private String oldPrescriptionId;

    @NotBlank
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
