package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentDao appointmentDao;

    @Autowired
    public AppointmentServiceImpl(final AppointmentDao appointmentDao) {
        this.appointmentDao = appointmentDao;
    }

    @Override
    public Appointment findById(UUID id) {
        return appointmentDao.findById(id);
    }

    @Override
    public List<Appointment> findByMedic(User medic) {
        return appointmentDao.findByMedic(medic);
    }

    @Override
    public List<Appointment> findByPatient(User patient) {
        return appointmentDao.findByPatient(patient);
    }

    @Override
    public List<Appointment> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentDao.findByDateRange(startDate, endDate);
    }

    @Override
    public List<Appointment> findByMedicAndDateRange(User medic, LocalDateTime startDate, LocalDateTime endDate) {
        return appointmentDao.findByMedicAndDateRange(medic, startDate, endDate);
    }

    @Override
    public List<Appointment> findAll() {
        return appointmentDao.findAll();
    }

    @Override
    public Appointment create(final User medic, final User patient, final LocalDateTime appointmentAt,
            final String reason) {
        return appointmentDao.create(medic, patient, appointmentAt, reason);
    }

    @Override
    public Appointment update(final Appointment appointment) {
        return appointmentDao.update(appointment);
    }

    @Override
    public void delete(final UUID id) {
        appointmentDao.delete(id);
    }
}
