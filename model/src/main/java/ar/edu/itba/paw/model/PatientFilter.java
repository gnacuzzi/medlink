package ar.edu.itba.paw.model;

import java.util.UUID;

public class PatientFilter {

    private final UUID medicId;
    private final String name;
    private final String affiliateNumber;
    private final String idNumber;
    private final String coverageName;
    private final int page;
    private final int pageSize;

    public PatientFilter(final UUID medicId,
                         final String name,
                         final String affiliateNumber,
                         final String idNumber,
                         final String coverageName,
                         final int page,
                         final int pageSize) {
        this.medicId = medicId;
        this.name = name;
        this.affiliateNumber = affiliateNumber;
        this.idNumber = idNumber;
        this.coverageName = coverageName;
        this.page = page;
        this.pageSize = pageSize;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public String getName() {
        return name;
    }

    public String getAffiliateNumber() {
        return affiliateNumber;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getCoverageName() {
        return coverageName;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public PatientFilter withPagination(final int newPage, final int newPageSize) {
        return new PatientFilter(medicId, name, affiliateNumber, idNumber, coverageName, newPage, newPageSize);
    }
}
