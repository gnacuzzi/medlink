package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentService {
    Appointment findById(UUID id);

    List<Appointment> findByMedic(Medic medic);

    List<Appointment> findByPatient(Patient patient);

    List<Appointment> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<Appointment> findByMedicAndDateRange(Medic medic, LocalDateTime startDate, LocalDateTime endDate);

    List<Appointment> findAll();

    Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason);

    Appointment update(Appointment appointment);

    void delete(UUID id);
}
