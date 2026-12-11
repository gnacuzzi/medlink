package ar.edu.itba.paw.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AppointmentAvailabilityDay {

    private final LocalDate date;
    private final List<TimeSlotDto> slots;

    public AppointmentAvailabilityDay(final LocalDate date, final List<TimeSlotDto> slots) {
        this.date = date;
        this.slots = slots == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(slots));
    }

    public LocalDate getDate() {
        return date;
    }

    public List<TimeSlotDto> getSlots() {
        return slots;
    }
}
