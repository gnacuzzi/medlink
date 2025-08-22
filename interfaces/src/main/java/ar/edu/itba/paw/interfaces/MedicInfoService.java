package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.MedicInfo;

import java.util.List;
import java.util.UUID;

public interface MedicInfoService {
    MedicInfo findById(UUID id);

    MedicInfo findByLicenseNumber(String licenseNumber);

    List<MedicInfo> findBySpecialty(String specialty);

    List<MedicInfo> findAll();

    MedicInfo create(String licenseNumber, String specialty);

    MedicInfo update(MedicInfo medicInfo);

    void delete(UUID id);
}
