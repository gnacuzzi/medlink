package ar.edu.itba.paw.model;

import java.util.UUID;

public class MedicFilter {

    private final UUID patientId;
    private final String specialty;
    private final String licenseNumber;
    private final int page;
    private final int pageSize;

    public MedicFilter(final UUID patientId,
                       final String specialty,
                       final String licenseNumber,
                       final int page,
                       final int pageSize) {
        this.patientId = patientId;
        this.specialty = specialty;
        this.licenseNumber = licenseNumber;
        this.page = page;
        this.pageSize = pageSize;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public MedicFilter withPagination(final int newPage, final int newPageSize) {
        return new MedicFilter(patientId, specialty, licenseNumber, newPage, newPageSize);
    }
}
