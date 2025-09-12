package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.dto.*;
import ar.edu.itba.paw.model.Medic;

import java.util.List;
import java.util.UUID;

public interface MedicService {
    Medic findById(UUID id);

    List<Medic> findAll(UUID userId, String specialty, String licenseNumber);

    PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page, int pageSize);

    Medic create(CreateMedicRequestDto createMedicRequestDto);

    Medic update(UUID id, UpdateMedicRequestDto updateMedicRequestDto);

    void delete(UUID id);

    Medic createOrUpdateMedic(CreateFullMedicRequestDto createFullMedicRequestDto);
}
