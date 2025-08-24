package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.MedicRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicServiceImpl implements MedicService {
    private final MedicDao medicDao;
    private final UserService userService;

    @Autowired
    public MedicServiceImpl(final MedicDao medicDao, final UserService userService) {
        this.medicDao = medicDao;
        this.userService = userService;
    }

    @Override
    public Medic findById(final UUID id) {
        MedicRow row = medicDao.findById(id);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public Medic findByUserId(final UUID userId) {
        MedicRow row = medicDao.findByUserId(userId);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public Medic findByLicenseNumber(final String licenseNumber) {
        MedicRow row = medicDao.findByLicenseNumber(licenseNumber);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public List<Medic> findBySpecialty(final String specialty) {
        List<MedicRow> rows = medicDao.findBySpecialty(specialty);
        return rows.stream()
                .map(this::buildMedicFromRow)
                .toList();
    }

    @Override
    public List<Medic> findAll() {
        List<MedicRow> rows = medicDao.findAll();
        return rows.stream()
                .map(this::buildMedicFromRow)
                .toList();
    }

    @Override
    public Medic create(final UUID userId, final String licenseNumber, final String specialty) {
        MedicRow row = medicDao.create(userId, licenseNumber, specialty);
        return buildMedicFromRow(row);
    }

    @Override
    public Medic update(final Medic medic) {
        // Convert Medic to MedicRow for update
        MedicRow row = new MedicRow();
        row.setId(medic.getId());
        row.setUserId(medic.getUser().getId());
        row.setLicenseNumber(medic.getLicenseNumber());
        row.setSpecialty(medic.getSpecialty());
        row.setCreatedAt(medic.getCreatedAt());
        row.setUpdatedAt(medic.getUpdatedAt());
        
        MedicRow updatedRow = medicDao.update(row);
        return buildMedicFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        medicDao.delete(id);
    }

    private Medic buildMedicFromRow(MedicRow row) {
        User user = userService.findById(row.getUserId());
        if (user == null) {
            throw new IllegalStateException("User not found for medic: " + row.getId());
        }
        
        Medic medic = new Medic(user, row.getLicenseNumber(), row.getSpecialty());
        medic.setId(row.getId());
        medic.setCreatedAt(row.getCreatedAt());
        medic.setUpdatedAt(row.getUpdatedAt());
        return medic;
    }
}
