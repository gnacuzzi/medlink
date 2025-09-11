package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.dto.PaginatedResult;

import java.util.List;
import java.util.UUID;

public interface MedicDao {
    Medic findById(UUID id);

    List<Medic> findAll(UUID userId, String specialty, String licenseNumber);

    PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page, int pageSize);

    Medic create(Medic medic);

    Medic update(Medic medic);

    void delete(UUID id);
}
