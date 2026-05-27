package ar.edu.itba.paw.model;

import java.util.UUID;

public class RequestPrescriptionFilter {

    private final UUID patientId;
    private final UUID medicId;
    private final UUID oldPrescriptionId;
    private final RequestPrescriptionStatus status;
    private final int page;
    private final int pageSize;

    public RequestPrescriptionFilter(final UUID patientId,
                                     final UUID medicId,
                                     final UUID oldPrescriptionId,
                                     final RequestPrescriptionStatus status,
                                     final int page,
                                     final int pageSize) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.oldPrescriptionId = oldPrescriptionId;
        this.status = status;
        this.page = page;
        this.pageSize = pageSize;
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

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public RequestPrescriptionFilter withPagination(final int newPage, final int newPageSize) {
        return new RequestPrescriptionFilter(patientId, medicId, oldPrescriptionId, status, newPage, newPageSize);
    }
}
