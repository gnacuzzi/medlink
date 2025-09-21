package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Medic;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MedicService {
    Medic findById(UUID id);

    List<Medic> findAll(UUID userId, String specialty, String licenseNumber);

    PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page, int pageSize);

    Medic create(UUID userId, String licenseNumber, String specialty);

    Medic update(UUID id, String licenseNumber, String specialty, String address, String city, String postalCode, String country);

    Medic updateAppointmentDuration(UUID id, String appointmentDuration);

    void delete(UUID id);

    Medic createOrUpdateMedic(String idNumber, String firstName, String lastName, LocalDate dateOfBirth, 
                             String email, String mobile, String licenseNumber, String specialty, String password);
}
