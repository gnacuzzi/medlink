package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;

import java.util.List;
import java.util.UUID;

public interface MedicService {
    Medic findById(UUID id);

    Medic findByUserId(UUID userId);

    Medic findByLicenseNumber(String licenseNumber);

    List<Medic> findBySpecialty(String specialty);

    List<Medic> findAll();

    Medic create(UUID userId, String licenseNumber, String specialty);

    Medic update(Medic medic);

    void delete(UUID id);
    
    List<Medic> findMedicsWithFilters(String specialty, String licenseNumber);
    
    Medic createOrUpdateMedic(String email, String licenseNumber, String specialty, 
                              String idNumber, String firstName, String lastName, 
                              String mobile, String passwordHash);
}
