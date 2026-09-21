package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.ValidScheduleRequest;

import javax.validation.constraints.NotBlank;
import java.util.Collections;
import java.util.List;

@ValidScheduleRequest
public class CreateScheduleDto implements ScheduleRequestData {

    @NotBlank
    private String medicId;

    @NotBlank(message = "{scheduleForm.weekday.required}")
    private String weekday;

    @NotBlank(message = "{scheduleForm.startTime.required}")
    private String startTime;

    @NotBlank(message = "{scheduleForm.endTime.required}")
    private String endTime;

    public String getMedicId() {
        return medicId;
    }

    public void setMedicId(final String medicId) {
        this.medicId = medicId;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(final String weekday) {
        this.weekday = weekday;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(final String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(final String endTime) {
        this.endTime = endTime;
    }

    @Override
    public String scheduleMedicId() { return medicId; }

    @Override
    public List<String> scheduleWeekdays() {
        return weekday == null ? Collections.emptyList() : Collections.singletonList(weekday);
    }

    @Override
    public String scheduleWeekdaysField() { return "weekday"; }

    @Override
    public String scheduleStartTime() { return startTime; }

    @Override
    public String scheduleEndTime() { return endTime; }
}
