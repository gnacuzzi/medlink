package ar.edu.itba.paw.model.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Schedule persistence operations
 */
public class ScheduleRow {
    private UUID id;
    private UUID medicOfficeId;
    private DayOfWeek weekday;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public ScheduleRow() {
    }

    // Constructor with required fields
    public ScheduleRow(UUID medicOfficeId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        this.medicOfficeId = medicOfficeId;
        this.weekday = weekday;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMedicOfficeId() {
        return medicOfficeId;
    }

    public void setMedicOfficeId(UUID medicOfficeId) {
        this.medicOfficeId = medicOfficeId;
    }

    public DayOfWeek getWeekday() {
        return weekday;
    }

    public void setWeekday(DayOfWeek weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
