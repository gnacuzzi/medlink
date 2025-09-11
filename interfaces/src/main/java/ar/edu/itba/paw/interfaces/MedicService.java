package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.*;

import java.util.List;
import java.util.UUID;

public interface MedicService {
    MedicDto findById(UUID id);

    List<MedicDto> findAll(UUID userId, String specialty, String licenseNumber);

    PaginatedResult<MedicDto> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page, int pageSize);

    MedicDto create(CreateMedicRequestDto createMedicRequestDto);

    MedicDto update(UUID id, UpdateMedicRequestDto updateMedicRequestDto);

    void delete(UUID id);

    MedicDto createOrUpdateMedic(CreateFullMedicRequestDto createFullMedicRequestDto);
}
