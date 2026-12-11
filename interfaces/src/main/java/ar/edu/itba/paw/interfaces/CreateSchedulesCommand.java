package ar.edu.itba.paw.interfaces;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.UUID;

public final class CreateSchedulesCommand {

    private final UUID medicId;
    private final List<DayOfWeek> weekdays;
    private final LocalTime startTime;
    private final LocalTime endTime;

    public CreateSchedulesCommand(final UUID medicId,
                                  final List<DayOfWeek> weekdays,
                                  final LocalTime startTime,
                                  final LocalTime endTime) {
        this.medicId = medicId;
        this.weekdays = weekdays == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(new LinkedHashSet<>(weekdays)));
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public List<DayOfWeek> getWeekdays() {
        return weekdays;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}
