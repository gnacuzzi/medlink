package ar.edu.itba.paw.webapp.form;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import ar.edu.itba.paw.webapp.constraints.ValidTimeRange;
import ar.edu.itba.paw.webapp.constraints.ValidScheduleDuration;
import ar.edu.itba.paw.webapp.constraints.ValidBusinessHours;

@ValidTimeRange
@ValidScheduleDuration(minMinutes = 30, maxHours = 12)
@ValidBusinessHours(earliestHour = 6, latestHour = 22)
public class ScheduleForm {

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
}
