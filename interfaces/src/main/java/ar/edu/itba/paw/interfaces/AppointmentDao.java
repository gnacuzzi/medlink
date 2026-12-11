package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentDao {
    Optional<Appointment> findById(UUID id);

    Optional<Appointment> findByIdForUpdate(UUID id);

    Optional<Appointment> findDetailById(UUID id);

    PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate, LocalDateTime endDate, boolean isDescending,
            int page, int pageSize);

    List<Appointment> findInRange(UUID medicId, UUID patientId, LocalDateTime startDate, LocalDateTime endDate, boolean isDescending);

    Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason);

    void delete(UUID id);

    boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId);

    PaginatedResult<Medic> findMedicsByPatient(UUID patientId, String specialty, String licenseNumber,
                                               int page, int pageSize);

    PaginatedResult<Patient> findPatientsByMedic(UUID medicId, String name, String affiliateNumber, String idNumber, String coverageName, String medicEmail,
                                                 int page, int pageSize);

    boolean isOwnedByPatientUsername(UUID appointmentId, String username);

    boolean isOwnedByMedicUsername(UUID appointmentId, String username);

    long countPendingAppointmentsByMedic(UUID medicId);

    long countPendingAppointmentsByPatient(UUID patientId);

    long countUniqueMedicsByPatient(UUID patientId);

    long countUniquePatientsByMedic(UUID medicId);

    boolean hasAppointmentBetweenMedicAndPatient(UUID patientId, String medicUsername);
}
