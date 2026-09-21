package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.ValidScheduleRequest;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@ValidScheduleRequest
public class CreateSchedulesDto implements ScheduleRequestData {

    @NotBlank
    private String medicId;

    @NotEmpty(message = "{scheduleForm.weekday.required}")
    private List<String> weekdays;

    @NotBlank(message = "{scheduleForm.startTime.required}")
    private String startTime;

    @NotBlank(message = "{scheduleForm.endTime.required}")
    private String endTime;

    public String getMedicId() { return medicId; }
    public void setMedicId(final String medicId) { this.medicId = medicId; }
    public List<String> getWeekdays() { return weekdays; }
    public void setWeekdays(final List<String> weekdays) { this.weekdays = weekdays; }
    public String getStartTime() { return startTime; }
    public void setStartTime(final String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(final String endTime) { this.endTime = endTime; }

    @Override
    public String scheduleMedicId() { return medicId; }
    @Override
    public List<String> scheduleWeekdays() { return weekdays; }
    @Override
    public String scheduleWeekdaysField() { return "weekdays"; }
    @Override
    public String scheduleStartTime() { return startTime; }
    @Override
    public String scheduleEndTime() { return endTime; }
}
