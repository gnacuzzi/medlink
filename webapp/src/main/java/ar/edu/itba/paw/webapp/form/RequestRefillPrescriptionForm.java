package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import java.util.UUID;

public class RequestRefillPrescriptionForm {

    private UUID oldPrescriptionId;

    private UUID patientId;

    @NotBlank(message = "{appointmentForm.reason.required}")
    private String patientReason;


    public UUID getOldPrescriptionId() {
        return oldPrescriptionId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getPatientReason() {
        return patientReason;
    }

    public void setOldPrescriptionId(UUID oldPrescriptionId) {
        this.oldPrescriptionId = oldPrescriptionId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public void setPatientReason(String patientReason) {
        this.patientReason = patientReason;
    }
}
