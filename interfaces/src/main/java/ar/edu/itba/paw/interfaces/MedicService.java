package ar.edu.itba.paw.interfaces;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.Schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicService {
        Optional<Medic> findById(UUID id);

        Optional<Medic> findByUserId(UUID userId);

        Optional<Medic> findByEmail(String email);

        Optional<Medic> findByLicenseNumber(String licenseNumber);

        PaginatedResult<Medic> findAll(MedicFilter filter);

        PaginatedResult<Medic> findAll(UUID userId, String specialty, String licenseNumber, int page,
                        int pageSize);

        Medic update(UUID id, String licenseNumber, String specialty, String address, String city, String postalCode,
                        String country);

        Medic updateAppointmentDuration(UUID id, LocalTime appointmentDuration);

        LocalTime getAppointmentDuration(UUID id);

        Medic createOrUpdateMedic(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                        String email, String mobile, String licenseNumber, String specialty, String password,
                        String locale, String name, String address, String city, String postalCode, String country);

        Medic updateOfficeData(UUID medicId, String name, String address, String city,
                        String postalCode, String country, LocalTime appointmentDuration);

        List<Schedule> getMedicSchedules(UUID medicId);

        boolean isLicenseNumberInUse(String licenseNumber, UUID excludeMedicId);

        Medic create(CreateMedicCommand command);

        Medic update(UpdateMedicCommand command, AuthenticatedActor actor, Predicate<LocalDateTime> versionMatches);

        MedicStats getStats(UUID medicId);

}
