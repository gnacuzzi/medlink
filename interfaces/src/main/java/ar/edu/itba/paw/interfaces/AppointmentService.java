package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentService {
    Appointment findById(UUID id);

    List<Appointment> findByMedic(User medic);

    List<Appointment> findByPatient(User patient);

    List<Appointment> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<Appointment> findByMedicAndDateRange(User medic, LocalDateTime startDate, LocalDateTime endDate);

    List<Appointment> findAll();

    Appointment create(User medic, User patient, LocalDateTime appointmentAt, String reason);

    Appointment update(Appointment appointment);

    void delete(UUID id);
}
