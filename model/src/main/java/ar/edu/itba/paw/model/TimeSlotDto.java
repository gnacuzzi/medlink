package ar.edu.itba.paw.model;

import java.time.LocalDateTime;

public class TimeSlotDto {

    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public TimeSlotDto(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
