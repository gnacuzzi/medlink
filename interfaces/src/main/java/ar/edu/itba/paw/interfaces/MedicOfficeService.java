package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.MedicOffice;

import java.util.List;
import java.util.UUID;

public interface MedicOfficeService {
    MedicOffice findById(UUID id);

    List<MedicOffice> findByMedicId(UUID medicId);

    List<MedicOffice> findByOfficeLocationId(UUID officeLocationId);

    List<MedicOffice> findAll();

    MedicOffice create(UUID medicId, UUID officeLocationId);

    MedicOffice update(MedicOffice medicOffice);

    void delete(UUID id);
}
