package ar.edu.itba.paw.webapp.form;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import ar.edu.itba.paw.webapp.constraints.ValidTimeRange;
import ar.edu.itba.paw.webapp.constraints.ValidScheduleDuration;
import ar.edu.itba.paw.webapp.constraints.ValidBusinessHours;
import ar.edu.itba.paw.webapp.constraints.NoScheduleOverlap;

@ValidTimeRange
@ValidScheduleDuration(minMinutes = 30, maxHours = 12)
@ValidBusinessHours(earliestHour = 6, latestHour = 22)
@NoScheduleOverlap
public class ScheduleForm {

    private UUID medicId;

    @NotEmpty(message = "{scheduleForm.weekday.required}")
    private List<DayOfWeek> weekdays;

    @NotNull(message = "{scheduleForm.startTime.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "{scheduleForm.endTime.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime endTime;

    public List<DayOfWeek> getWeekdays() {
        return weekdays;
    }

    public void setWeekdays(List<DayOfWeek> weekdays) {
        this.weekdays = weekdays;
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

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }
}
