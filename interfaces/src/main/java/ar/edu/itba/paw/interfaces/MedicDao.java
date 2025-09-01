package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;

import java.util.List;
import java.util.UUID;

public interface MedicDao {
    Medic findById(UUID id);

    Medic findByUserId(UUID userId);

    Medic findByLicenseNumber(String licenseNumber);

    List<Medic> findBySpecialty(String specialty);

    List<Medic> findAll(String specialty, String licenseNumber);

    Medic create(Medic medic);

    Medic update(Medic medic);

    void delete(UUID id);
}
