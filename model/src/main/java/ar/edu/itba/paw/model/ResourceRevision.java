package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class ResourceRevision {

    private ResourceRevision() {
    }

    public static LocalDateTime next(final LocalDateTime previous) {
        final LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        return previous != null && !now.isAfter(previous)
                ? previous.truncatedTo(ChronoUnit.MILLIS).plus(1, ChronoUnit.MILLIS)
                : now;
    }
}
