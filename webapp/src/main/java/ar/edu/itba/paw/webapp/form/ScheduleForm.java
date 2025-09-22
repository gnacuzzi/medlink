package ar.edu.itba.paw.webapp.form;

import java.time.DayOfWeek;
import java.time.LocalTime;

import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class ScheduleForm {

    @NotNull(message = "{scheduleForm.weekday.required}")
    private DayOfWeek weekday;

    @NotNull(message = "{scheduleForm.startTime.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "{scheduleForm.endTime.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime endTime;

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
}
