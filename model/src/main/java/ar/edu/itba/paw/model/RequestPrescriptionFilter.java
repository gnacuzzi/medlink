package ar.edu.itba.paw.model;

import java.util.UUID;

public class RequestPrescriptionFilter {

    private final UUID patientId;
    private final UUID medicId;
    private final UUID oldPrescriptionId;
    private final RequestPrescriptionStatus status;
    private final boolean completed;
    private final int page;
    private final int pageSize;

    public RequestPrescriptionFilter(final UUID patientId,
                                     final UUID medicId,
                                     final UUID oldPrescriptionId,
                                     final RequestPrescriptionStatus status,
                                     final int page,
                                     final int pageSize) {
        this(patientId, medicId, oldPrescriptionId, status, false, page, pageSize);
    }

    private RequestPrescriptionFilter(final UUID patientId,
                                      final UUID medicId,
                                      final UUID oldPrescriptionId,
                                      final RequestPrescriptionStatus status,
                                      final boolean completed,
                                      final int page,
                                      final int pageSize) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.oldPrescriptionId = oldPrescriptionId;
        this.status = status;
        this.completed = completed;
        this.page = page;
        this.pageSize = pageSize;
    }

    public static RequestPrescriptionFilter completed(final UUID patientId,
                                                      final UUID medicId,
                                                      final int page,
                                                      final int pageSize) {
        return new RequestPrescriptionFilter(patientId, medicId, null, null, true, page, pageSize);
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getOldPrescriptionId() {
        return oldPrescriptionId;
    }

    public RequestPrescriptionStatus getStatus() {
        return status;
    }

    public boolean isCompleted() {
        return completed;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public RequestPrescriptionFilter withPagination(final int newPage, final int newPageSize) {
        return new RequestPrescriptionFilter(
                patientId, medicId, oldPrescriptionId, status, completed, newPage, newPageSize);
    }
}
