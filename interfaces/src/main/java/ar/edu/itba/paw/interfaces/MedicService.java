package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.dto.CreateFullMedicRequestDto;
import ar.edu.itba.paw.model.dto.CreateMedicRequestDto;
import ar.edu.itba.paw.model.dto.MedicDto;
import ar.edu.itba.paw.model.dto.UpdateMedicRequestDto;

import java.util.List;
import java.util.UUID;

public interface MedicService {
    MedicDto findById(UUID id);

    MedicDto findByUserId(UUID userId);

    MedicDto findByLicenseNumber(String licenseNumber);

    List<MedicDto> findBySpecialty(String specialty);

    List<MedicDto> findAll(String specialty, String licenseNumber);

    MedicDto create(CreateMedicRequestDto createMedicRequestDto);

    MedicDto update(UUID id, UpdateMedicRequestDto updateMedicRequestDto);

    void delete(UUID id);

    MedicDto createOrUpdateMedic(CreateFullMedicRequestDto createFullMedicRequestDto);
}
