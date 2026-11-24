package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Schedule;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ScheduleDto {

    private String id;
    private String medicId;
    private String weekday;
    private String startTime;
    private String endTime;
    private String createdAt;
    private String updatedAt;
    private Links links;

    public ScheduleDto() {
    }

    public static ScheduleDto fromSchedule(final Schedule schedule, final UriInfo uriInfo) {
        final ScheduleDto dto = new ScheduleDto();
        dto.id = schedule.getId().toString();
        dto.medicId = schedule.getMedicId() == null ? null : schedule.getMedicId().toString();
        dto.weekday = schedule.getWeekday() == null ? null : schedule.getWeekday().name();
        dto.startTime = schedule.getStartTime() == null ? null : schedule.getStartTime().toString();
        dto.endTime = schedule.getEndTime() == null ? null : schedule.getEndTime().toString();
        dto.createdAt = schedule.getCreatedAt() == null ? null : schedule.getCreatedAt().toString();
        dto.updatedAt = schedule.getUpdatedAt() == null ? null : schedule.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("schedules").path(dto.id).build();
        if (dto.medicId != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics").path(dto.medicId).build();
        }
        dto.links = links;

        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI medic;
    }
}
