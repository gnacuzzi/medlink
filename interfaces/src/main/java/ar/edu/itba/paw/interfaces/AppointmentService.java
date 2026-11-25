package ar.edu.itba.paw.interfaces;

import java.util.function.Predicate;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.AppointmentFilter;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.TimeSlotDto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentService {
    Optional<Appointment> findById(UUID id);

    Optional<Appointment> findById(UUID id, AuthenticatedActor actor);

    PaginatedResult<Appointment> findAll(AppointmentFilter filter);

    PaginatedResult<Appointment> findAll(AppointmentFilter filter, AuthenticatedActor actor);

    PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate, LocalDateTime endDate, boolean isDescending,
            int page, int pageSize);

    PaginatedResult<Medic> findMedicsByPatient(UUID patientId, String specialty, String licenseNumber,
                                                      int page, int pageSize);

    PaginatedResult<Patient> findPatientsByMedic(UUID medicId, String name, String affiliateNumber, String idNumber, String coverageName, String medicEmail,
                                                        int page, int pageSize);

    Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason);

    Appointment create(CreateAppointmentCommand command, AuthenticatedActor actor);

    void delete(UUID id);

    void cancel(CancelAppointmentCommand command, AuthenticatedActor actor, Predicate<LocalDateTime> versionMatches);

    List<TimeSlotDto> getTimeSlotsAvailableByDate(UUID medicId, UUID patientId, LocalDate date);

    List<AppointmentAvailabilityDay> getAvailability(UUID medicId, UUID patientId, LocalDate startDate,
                                                     int days, AuthenticatedActor actor);

    boolean isOwnedByPatientUsername(UUID appointmentId, String username);

    boolean isOwnedByMedicUsername(UUID appointmentId, String username);

    boolean canCancelByPatientUsername(UUID appointmentId, String username);

    boolean canCancelByMedicUsername(UUID appointmentId, String username);

    long countPendingAppointmentsByMedic(UUID medicId);

    long countPendingAppointmentsByPatient(UUID patientId);

    long countUniqueMedicsByPatient(UUID patientId);

    long countUniquePatientsByMedic(UUID medicId);

    boolean hasAppointmentWithMedic(UUID patientId, String medicUsername);
}
