package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.AppointmentRow;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentDao {
    AppointmentRow findById(UUID id);

    List<AppointmentRow> findByMedic(Medic medic);

    List<AppointmentRow> findByPatient(Patient patient);

    List<AppointmentRow> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<AppointmentRow> findByMedicAndDateRange(Medic medic, LocalDateTime startDate, LocalDateTime endDate);

    List<AppointmentRow> findAll();

    AppointmentRow create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason);

    AppointmentRow update(AppointmentRow appointmentRow);

    void delete(UUID id);
}
