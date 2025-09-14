package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
    public PaginatedResult<Appointment> findAll(Medic medic, Patient patient, LocalDateTime startDate, LocalDateTime endDate, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findAll(medic, patient, startDate, endDate, page, pageSize);
    }

    @Override
    public Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason) {
        //todo: chequear que no se pise con otro turno y que este dentro del rango del medico
        return appointmentDao.create(medic, patient, appointmentAt, reason);
    }

    @Override
    public Appointment update(Appointment appointment) {
        Appointment existingAppointment = appointmentDao.findById(appointment.getId());
        if (existingAppointment == null) {
            //todo: custom exception
            throw new IllegalArgumentException("Appointment with ID " + appointment.getId() + " does not exist.");
        }
        //todo: chequear que no se pise con otro turno
        return appointmentDao.update(appointment);
    }

    @Override
    public void delete(UUID id) {
        appointmentDao.delete(id);
    }
}
