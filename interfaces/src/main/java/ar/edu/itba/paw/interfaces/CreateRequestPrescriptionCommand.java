package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public final class CreateRequestPrescriptionCommand {

    private final UUID oldPrescriptionId;
    private final String patientReason;

    public CreateRequestPrescriptionCommand(final UUID oldPrescriptionId, final String patientReason) {
        this.oldPrescriptionId = oldPrescriptionId;
        this.patientReason = patientReason;
    }

    public UUID getOldPrescriptionId() {
        return oldPrescriptionId;
    }

    public String getPatientReason() {
        return patientReason;
    }
}
