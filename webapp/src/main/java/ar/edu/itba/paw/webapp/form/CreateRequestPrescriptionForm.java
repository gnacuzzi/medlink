package ar.edu.itba.paw.webapp.form;

import java.util.UUID;

import javax.validation.constraints.NotBlank;

public class CreateRequestPrescriptionForm {
    private UUID oldPrescriptionId;
    private UUID patientId;

    @NotBlank(message = "{createRequestPrescriptionForm.patientReason.required}")
    private String patientReason;

    public UUID getOldPrescriptionId() {
        return oldPrescriptionId;
    }

    public void setOldPrescriptionId(UUID oldPrescriptionId) {
        this.oldPrescriptionId = oldPrescriptionId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public String getPatientReason() {
        return patientReason;
    }

    public void setPatientReason(String patientReason) {
        this.patientReason = patientReason;
    }
}
