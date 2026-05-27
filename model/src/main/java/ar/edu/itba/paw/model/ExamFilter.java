package ar.edu.itba.paw.model;

import java.util.UUID;

public class ExamFilter {

    private final UUID appointmentId;
    private final UUID patientId;
    private final UUID medicId;
    private final String type;
    private final ExamStatus status;
    private final int page;
    private final int pageSize;

    public ExamFilter(final UUID appointmentId,
                      final UUID patientId,
                      final UUID medicId,
                      final String type,
                      final ExamStatus status,
                      final int page,
                      final int pageSize) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.medicId = medicId;
        this.type = type;
        this.status = status;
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

    public String getType() {
        return type;
    }

    public ExamStatus getStatus() {
        return status;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public ExamFilter withPagination(final int newPage, final int newPageSize) {
        return new ExamFilter(appointmentId, patientId, medicId, type, status, newPage, newPageSize);
    }
}
