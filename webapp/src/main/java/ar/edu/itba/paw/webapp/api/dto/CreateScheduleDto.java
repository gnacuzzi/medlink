package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;

public class CreateScheduleDto {

    @NotBlank
    private String medicId;

    @NotBlank
    private String weekday;

    @NotBlank
    private String startTime;

    @NotBlank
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
}
