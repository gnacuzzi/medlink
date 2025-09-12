package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.dto.AppointmentDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AppointmentService {
    Appointment findById(UUID id);

    PaginatedResult<AppointmentDto> findAll(Medic medic, Patient patient, LocalDateTime startDate, LocalDateTime endDate, int page, int pageSize);

    Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason);

    Appointment update(Appointment appointment);

    void delete(UUID id);
}
