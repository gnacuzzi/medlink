package ar.edu.itba.paw.model;

import java.util.UUID;

public class PrescriptionFilter {

    private final UUID appointmentId;
    private final UUID patientId;
    private final UUID medicId;
    private final Boolean isBought;
    private final int page;
    private final int pageSize;

    public PrescriptionFilter(final UUID appointmentId,
                              final UUID patientId,
                              final UUID medicId,
                              final Boolean isBought,
                              final int page,
                              final int pageSize) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.medicId = medicId;
        this.isBought = isBought;
        this.page = page;
        this.pageSize = pageSize;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public Boolean getIsBought() {
        return isBought;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public PrescriptionFilter withPagination(final int newPage, final int newPageSize) {
        return new PrescriptionFilter(appointmentId, patientId, medicId, isBought, newPage, newPageSize);
    }
}
