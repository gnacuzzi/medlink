package ar.edu.itba.paw.interfaces;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class CreatePrescriptionCommand {

    private final UUID patientId;
    private final UUID medicId;
    private final UUID appointmentId;
    private final String description;
    private final String frequency;
    private final List<UUID> fileIds;

    public CreatePrescriptionCommand(final UUID patientId,
                                     final UUID medicId,
                                     final UUID appointmentId,
                                     final String description,
                                     final String frequency,
                                     final List<UUID> fileIds) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.appointmentId = appointmentId;
        this.description = description;
        this.frequency = frequency;
        this.fileIds = fileIds == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(fileIds));
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public String getDescription() {
        return description;
    }

    public String getFrequency() {
        return frequency;
    }

    public List<UUID> getFileIds() {
        return fileIds;
    }
}
