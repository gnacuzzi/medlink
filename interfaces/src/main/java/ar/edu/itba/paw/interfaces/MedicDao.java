package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;

import java.util.List;
import java.util.UUID;

public interface MedicDao {
    Medic findById(UUID id);

    List<Medic> findAll(UUID userId, String specialty, String licenseNumber);

    Medic create(Medic medic);

    Medic update(Medic medic);

    void delete(UUID id);
}
