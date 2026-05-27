package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class AppointmentFilter {

    private final UUID medicId;
    private final UUID patientId;
    private final LocalDateTime from;
    private final LocalDateTime to;
    private final Status status;
    private final boolean descending;
    private final int page;
    private final int pageSize;

    public AppointmentFilter(final UUID medicId,
                             final UUID patientId,
                             final LocalDateTime from,
                             final LocalDateTime to,
                             final Status status,
                             final boolean descending,
                             final int page,
                             final int pageSize) {
        this.medicId = medicId;
        this.patientId = patientId;
        this.from = from;
        this.to = to;
        this.status = status;
        this.descending = descending;
        this.page = page;
        this.pageSize = pageSize;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public LocalDateTime getTo() {
        return to;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isDescending() {
        return descending;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public AppointmentFilter withRange(final LocalDateTime newFrom, final LocalDateTime newTo) {
        return new AppointmentFilter(medicId, patientId, newFrom, newTo, status, descending, page, pageSize);
    }

    public AppointmentFilter withPagination(final int newPage, final int newPageSize) {
        return new AppointmentFilter(medicId, patientId, from, to, status, descending, newPage, newPageSize);
    }

    public enum Status {
        SCHEDULED,
        COMPLETED
    }
}
