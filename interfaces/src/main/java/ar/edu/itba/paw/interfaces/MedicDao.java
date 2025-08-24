package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.MedicRow;

import java.util.List;
import java.util.UUID;

public interface MedicDao {
    MedicRow findById(UUID id);

    MedicRow findByUserId(UUID userId);

    MedicRow findByLicenseNumber(String licenseNumber);

    List<MedicRow> findBySpecialty(String specialty);

    List<MedicRow> findAll();

    MedicRow create(UUID userId, String licenseNumber, String specialty);

    MedicRow update(MedicRow medicRow);

    void delete(UUID id);
}
