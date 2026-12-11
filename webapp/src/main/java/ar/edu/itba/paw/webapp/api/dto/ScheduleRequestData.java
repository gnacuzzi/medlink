package ar.edu.itba.paw.webapp.api.dto;

import java.util.List;

public interface ScheduleRequestData {
    String scheduleMedicId();
    List<String> scheduleWeekdays();
    String scheduleWeekdaysField();
    String scheduleStartTime();
    String scheduleEndTime();
}
