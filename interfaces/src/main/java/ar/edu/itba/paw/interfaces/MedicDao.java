package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface MedicDao {

        Optional<Medic> findByUserId(UUID userId);

        Optional<Medic> findById(UUID id);

        Optional<Medic> findByIdForUpdate(UUID id);

    void refreshAfterUpdate(Medic medic);

        /** Loads the user and accepted coverages needed by the detail representation. */
        Optional<Medic> findDetailById(UUID id);

        Optional<Medic> findByEmail(String email);

        Optional<Medic> findByLicenseNumber(String licenseNumber);

        PaginatedResult<Medic> findAll(UUID userId, String specialty, String licenseNumber, int page,
                        int pageSize);

        Medic create(UUID userId, String licenseNumber, String specialty);

        Medic update(UUID id, String licenseNumber, String specialty, String address, String city, String postalCode, String country);

        Medic updateOfficeData(UUID medicId, String name, String address, String city,
                        String postalCode, String country, LocalTime appointmentDuration);

        /** A null field leaves the value unchanged. An empty set clears the coverages. */
        Medic updateConsultationDetails(UUID medicId, BigDecimal appointmentPrice, Set<String> acceptedCoverageNames);

        List<Schedule> getMedicSchedules(UUID medicId);

        Optional<MedicStats> getStats(UUID medicId);

}
