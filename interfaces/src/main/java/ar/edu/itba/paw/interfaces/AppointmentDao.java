package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.PaginatedResult;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AppointmentDao {
    Appointment findById(UUID id);

    PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate, LocalDateTime endDate,
            int page, int pageSize);

    Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason);

    Appointment update(Appointment appointment);

    void delete(UUID id);

    boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId);
}
