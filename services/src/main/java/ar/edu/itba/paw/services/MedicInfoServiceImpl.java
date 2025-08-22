package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicInfoDao;
import ar.edu.itba.paw.interfaces.MedicInfoService;
import ar.edu.itba.paw.model.MedicInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicInfoServiceImpl implements MedicInfoService {

    private final MedicInfoDao medicInfoDao;

    @Autowired
    public MedicInfoServiceImpl(final MedicInfoDao medicInfoDao) {
        this.medicInfoDao = medicInfoDao;
    }

    @Override
    public MedicInfo findById(UUID id) {
        return medicInfoDao.findById(id);
    }

    @Override
    public MedicInfo findByLicenseNumber(String licenseNumber) {
        return medicInfoDao.findByLicenseNumber(licenseNumber);
    }

    @Override
    public List<MedicInfo> findBySpecialty(String specialty) {
        return medicInfoDao.findBySpecialty(specialty);
    }

    @Override
    public List<MedicInfo> findAll() {
        return medicInfoDao.findAll();
    }

    @Override
    public MedicInfo create(final String licenseNumber, final String specialty) {
        return medicInfoDao.create(licenseNumber, specialty);
    }

    @Override
    public MedicInfo update(final MedicInfo medicInfo) {
        return medicInfoDao.update(medicInfo);
    }

    @Override
    public void delete(final UUID id) {
        medicInfoDao.delete(id);
    }
}
