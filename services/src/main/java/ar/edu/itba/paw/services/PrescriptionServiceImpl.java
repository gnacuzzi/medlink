package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.Appointment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionDao prescriptionDao;

    @Autowired
    public PrescriptionServiceImpl(final PrescriptionDao prescriptionDao) {
        this.prescriptionDao = prescriptionDao;
    }

    @Override
    public Prescription findById(UUID id) {
        return prescriptionDao.findById(id);
    }

    @Override
    public List<Prescription> findByAppointment(Appointment appointment) {
        return prescriptionDao.findByAppointment(appointment);
    }

    @Override
    public List<Prescription> findByIsBought(boolean isBought) {
        return prescriptionDao.findByIsBought(isBought);
    }

    @Override
    public List<Prescription> findAll() {
        return prescriptionDao.findAll();
    }

    @Override
    public Prescription create(final Appointment appointment, final String frequency, final String description,
            final byte[] prescriptionFile) {
        return prescriptionDao.create(appointment, frequency, description, prescriptionFile);
    }

    @Override
    public Prescription update(final Prescription prescription) {
        return prescriptionDao.update(prescription);
    }

    @Override
    public void delete(final UUID id) {
        prescriptionDao.delete(id);
    }
}
