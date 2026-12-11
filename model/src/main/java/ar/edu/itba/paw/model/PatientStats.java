package ar.edu.itba.paw.model;

public final class PatientStats {
    private final long uniqueMedicsCount;
    private final long upcomingAppointmentsCount;
    private final long pendingExamsCount;
    private final long activePrescriptionsCount;

    public PatientStats(final long uniqueMedicsCount, final long upcomingAppointmentsCount,
                        final long pendingExamsCount, final long activePrescriptionsCount) {
        this.uniqueMedicsCount = uniqueMedicsCount;
        this.upcomingAppointmentsCount = upcomingAppointmentsCount;
        this.pendingExamsCount = pendingExamsCount;
        this.activePrescriptionsCount = activePrescriptionsCount;
    }

    public long getUniqueMedicsCount() { return uniqueMedicsCount; }
    public long getUpcomingAppointmentsCount() { return upcomingAppointmentsCount; }
    public long getPendingExamsCount() { return pendingExamsCount; }
    public long getActivePrescriptionsCount() { return activePrescriptionsCount; }
}
