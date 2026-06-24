package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.TimeSlotDto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class AppointmentAvailabilitySlotDto {

    private String startTime;
    private String endTime;
    private boolean available;
    private String reason;

    public AppointmentAvailabilitySlotDto() {
    }

    public static AppointmentAvailabilitySlotDto fromTimeSlot(final TimeSlotDto timeSlot) {
        final AppointmentAvailabilitySlotDto dto = new AppointmentAvailabilitySlotDto();
        dto.startTime = timeSlot.getStartTime() == null ? null : timeSlot.getStartTime().toString();
        dto.endTime = timeSlot.getEndTime() == null ? null : timeSlot.getEndTime().toString();
        dto.available = true;
        dto.reason = null;
        return dto;
    }
}
