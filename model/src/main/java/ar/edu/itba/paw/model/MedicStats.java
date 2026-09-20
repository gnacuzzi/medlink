package ar.edu.itba.paw.model;

public final class MedicStats {
    private final long uniquePatientsCount;
    private final long upcomingAppointmentsCount;
    private final long pendingExamsCount;
    private final long pendingPrescriptionRequestsCount;

    public MedicStats(final long uniquePatientsCount, final long upcomingAppointmentsCount,
                      final long pendingExamsCount, final long pendingPrescriptionRequestsCount) {
        this.uniquePatientsCount = uniquePatientsCount;
        this.upcomingAppointmentsCount = upcomingAppointmentsCount;
        this.pendingExamsCount = pendingExamsCount;
        this.pendingPrescriptionRequestsCount = pendingPrescriptionRequestsCount;
    }

    public long getUniquePatientsCount() { return uniquePatientsCount; }
    public long getUpcomingAppointmentsCount() { return upcomingAppointmentsCount; }
    public long getPendingExamsCount() { return pendingExamsCount; }
    public long getPendingPrescriptionRequestsCount() { return pendingPrescriptionRequestsCount; }
}
