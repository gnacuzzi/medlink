package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AppointmentDao {
    Appointment findById(UUID id);

    PaginatedResult<Appointment> findAll(Medic medic, Patient patient, LocalDateTime startDate, LocalDateTime endDate, int page, int pageSize);

    PaginatedResult<Medic> findAllByPatient(Patient patient, int page, int pageSize);

    PaginatedResult<Patient> findAllByMedic(Medic medic, int page, int pageSize);

    Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason);

    Appointment update(Appointment appointment);

    void delete(UUID id);

    boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId);
}
