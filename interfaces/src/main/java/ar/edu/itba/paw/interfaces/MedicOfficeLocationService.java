package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.MedicOfficeLocation;

import java.util.List;
import java.util.UUID;

public interface MedicOfficeLocationService {
    MedicOfficeLocation findById(UUID id);

    List<MedicOfficeLocation> findByCity(String city);

    List<MedicOfficeLocation> findByCountry(String country);

    List<MedicOfficeLocation> findAll();

    MedicOfficeLocation create(String name, String address, String city, String postalCode, String country);

    MedicOfficeLocation update(MedicOfficeLocation location);

    void delete(UUID id);
}
