package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.TimeSlotDto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class AppointmentAvailabilityDayDto {

    private String date;
    private List<AppointmentAvailabilitySlotDto> slots;

    public AppointmentAvailabilityDayDto() {
    }

    public static AppointmentAvailabilityDayDto of(final LocalDate date, final List<TimeSlotDto> slots) {
        final AppointmentAvailabilityDayDto dto = new AppointmentAvailabilityDayDto();
        dto.date = date == null ? null : date.toString();
        dto.slots = slots == null
                ? List.of()
                : slots.stream()
                        .map(AppointmentAvailabilitySlotDto::fromTimeSlot)
                        .collect(Collectors.toList());
        return dto;
    }

    public static AppointmentAvailabilityDayDto fromAvailability(final AppointmentAvailabilityDay availability) {
        return of(availability.getDate(), availability.getSlots());
    }
}
