package ar.edu.itba.paw.interfaces;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CreateExamCommand {

    private final UUID patientId;
    private final UUID medicId;
    private final UUID appointmentId;
    private final String description;
    private final String type;
    private final List<UUID> orderFileIds;

    public CreateExamCommand(final UUID patientId,
                             final UUID medicId,
                             final UUID appointmentId,
                             final String description,
                             final String type,
                             final List<UUID> orderFileIds) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.appointmentId = appointmentId;
        this.description = description;
        this.type = type;
        this.orderFileIds = orderFileIds == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(orderFileIds));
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

    public String getType() {
        return type;
    }

    public List<UUID> getOrderFileIds() {
        return orderFileIds;
    }
}
