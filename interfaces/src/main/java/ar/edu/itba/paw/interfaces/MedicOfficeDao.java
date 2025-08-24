package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.MedicOfficeRow;

import java.util.List;
import java.util.UUID;

public interface MedicOfficeDao {
    MedicOfficeRow findById(UUID id);

    List<MedicOfficeRow> findByMedicId(UUID medicId);

    List<MedicOfficeRow> findByOfficeLocationId(UUID officeLocationId);

    List<MedicOfficeRow> findAll();

    MedicOfficeRow create(UUID medicId, UUID officeLocationId);

    MedicOfficeRow update(MedicOfficeRow medicOfficeRow);

    void delete(UUID id);
}
