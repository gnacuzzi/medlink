package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicOfficeDao;
import ar.edu.itba.paw.interfaces.MedicOfficeService;
import ar.edu.itba.paw.model.MedicOffice;
import ar.edu.itba.paw.model.dto.MedicOfficeRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicOfficeServiceImpl implements MedicOfficeService {

    private final MedicOfficeDao medicOfficeDao;

    @Autowired
    public MedicOfficeServiceImpl(final MedicOfficeDao medicOfficeDao) {
        this.medicOfficeDao = medicOfficeDao;
    }

    @Override
    public MedicOffice findById(UUID id) {
        MedicOfficeRow row = medicOfficeDao.findById(id);
        if (row == null)
            return null;
        return buildMedicOfficeFromRow(row);
    }

    @Override
    public List<MedicOffice> findByMedicId(UUID medicId) {
        List<MedicOfficeRow> rows = medicOfficeDao.findByMedicId(medicId);
        return rows.stream()
                .map(this::buildMedicOfficeFromRow)
                .toList();
    }

    @Override
    public List<MedicOffice> findByOfficeLocationId(UUID officeLocationId) {
        List<MedicOfficeRow> rows = medicOfficeDao.findByOfficeLocationId(officeLocationId);
        return rows.stream()
                .map(this::buildMedicOfficeFromRow)
                .toList();
    }

    @Override
    public List<MedicOffice> findAll() {
        List<MedicOfficeRow> rows = medicOfficeDao.findAll();
        return rows.stream()
                .map(this::buildMedicOfficeFromRow)
                .toList();
    }

    @Override
    public MedicOffice create(UUID medicId, UUID officeLocationId) {
        MedicOfficeRow row = medicOfficeDao.create(medicId, officeLocationId);
        return buildMedicOfficeFromRow(row);
    }

    @Override
    public MedicOffice update(MedicOffice medicOffice) {
        // Convert MedicOffice to MedicOfficeRow for update
        MedicOfficeRow row = new MedicOfficeRow();
        row.setId(medicOffice.getId());
        row.setMedicId(medicOffice.getMedic().getId());
        row.setOfficeLocationId(medicOffice.getOfficeLocation().getId());

        MedicOfficeRow updatedRow = medicOfficeDao.update(row);
        return buildMedicOfficeFromRow(updatedRow);
    }

    @Override
    public void delete(UUID id) {
        medicOfficeDao.delete(id);
    }

    private MedicOffice buildMedicOfficeFromRow(MedicOfficeRow row) {
        // TODO: implement

        // Medic medic = medicService.findById(row.getMedicId());
        // if (medic == null) {
        // throw new IllegalStateException("Medic not found for medic office: " +
        // row.getId());
        // }

        // MedicOfficeLocation officeLocation =
        // medicOfficeLocationService.findById(row.getOfficeLocationId());
        // if (officeLocation == null) {
        // throw new IllegalStateException("Office location not found for medic office:
        // " + row.getId());
        // }

        // MedicOffice medicOffice = new MedicOffice(medic, officeLocation);
        // medicOffice.setId(row.getId());
        // return medicOffice;

        return new MedicOffice();
    }
}
