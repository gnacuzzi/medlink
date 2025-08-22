package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicOfficeLocationDao;
import ar.edu.itba.paw.interfaces.MedicOfficeLocationService;
import ar.edu.itba.paw.model.MedicOfficeLocation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicOfficeLocationServiceImpl implements MedicOfficeLocationService {

    private final MedicOfficeLocationDao medicOfficeLocationDao;

    @Autowired
    public MedicOfficeLocationServiceImpl(final MedicOfficeLocationDao medicOfficeLocationDao) {
        this.medicOfficeLocationDao = medicOfficeLocationDao;
    }

    @Override
    public MedicOfficeLocation findById(UUID id) {
        return medicOfficeLocationDao.findById(id);
    }

    @Override
    public List<MedicOfficeLocation> findByCity(String city) {
        return medicOfficeLocationDao.findByCity(city);
    }

    @Override
    public List<MedicOfficeLocation> findByCountry(String country) {
        return medicOfficeLocationDao.findByCountry(country);
    }

    @Override
    public List<MedicOfficeLocation> findAll() {
        return medicOfficeLocationDao.findAll();
    }

    @Override
    public MedicOfficeLocation create(final String name, final String address, final String city,
            final String postalCode, final String country) {
        return medicOfficeLocationDao.create(name, address, city, postalCode, country);
    }

    @Override
    public MedicOfficeLocation update(final MedicOfficeLocation location) {
        return medicOfficeLocationDao.update(location);
    }

    @Override
    public void delete(final UUID id) {
        medicOfficeLocationDao.delete(id);
    }
}
