package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.AppointmentConflictException;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidAppointmentTimeException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentDao appointmentDao;
    private final ScheduleService scheduleService;

    @Autowired
    public AppointmentServiceImpl(final AppointmentDao appointmentDao, final ScheduleService scheduleService) {
        this.appointmentDao = appointmentDao;
        this.scheduleService = scheduleService;
    }

    @Override
    public Appointment findById(UUID id) {
        if (id == null) {
            throw new InvalidParameterException("Appointment ID cannot be null");
        }
        Appointment appointment = appointmentDao.findById(id);
        if (appointment == null) {
            throw new AppointmentNotFoundException("Appointment with ID " + id + " not found");
        }
        return appointment;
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
    public PaginatedResult<Medic> findAllByPatient(Patient patient, int page, int pageSize) {
        if (patient == null || patient.getId() == null) {
            throw new InvalidParameterException("Patient and patient ID cannot be null");
        }
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findAllByPatient(patient, page, pageSize);
    }

    @Override
    public PaginatedResult<Patient> findAllByMedic(Medic medic, int page, int pageSize) {
        if (medic == null || medic.getId() == null) {
            throw new InvalidParameterException("Medic and medic ID cannot be null");
        }
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findAllByMedic(medic, page, pageSize);
    }

    @Override
    public Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason) {
        validateAppointmentParameters(medic, patient, appointmentAt, reason);
        
        if (appointmentAt.isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Cannot schedule appointments in the past");
        }

        DayOfWeek dayOfWeek = appointmentAt.getDayOfWeek();
        LocalTime timeOfDay = appointmentAt.toLocalTime();
        
        if (!scheduleService.isMedicAvailable(medic.getId(), dayOfWeek, timeOfDay)) {
            throw new InvalidAppointmentTimeException("Medic is not available at the requested time according to their schedule");
        }
        
        if (appointmentDao.hasConflictingAppointment(medic.getId(), appointmentAt, null)) {
            throw new AppointmentConflictException("Medic already has an appointment at this time");
        }
        
        return appointmentDao.create(medic, patient, appointmentAt, reason);
    }

    @Override
    public Appointment update(Appointment appointment) {
        if (appointment == null || appointment.getId() == null) {
            throw new InvalidParameterException("Appointment and appointment ID cannot be null");
        }
        
        Appointment existingAppointment = appointmentDao.findById(appointment.getId());
        if (existingAppointment == null) {
            throw new AppointmentNotFoundException("Appointment with ID " + appointment.getId() + " does not exist");
        }
        
        validateAppointmentParameters(appointment.getMedic(), appointment.getPatient(),
                                    appointment.getAppointmentAt(), appointment.getReason());
        
        if (appointment.getAppointmentAt().isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Cannot schedule appointments in the past");
        }
        
        DayOfWeek dayOfWeek = appointment.getAppointmentAt().getDayOfWeek();
        LocalTime timeOfDay = appointment.getAppointmentAt().toLocalTime();
        
        if (!scheduleService.isMedicAvailable(appointment.getMedic().getId(), dayOfWeek, timeOfDay)) {
            throw new InvalidAppointmentTimeException("Medic is not available at the requested time according to their schedule");
        }
        
        if (appointmentDao.hasConflictingAppointment(appointment.getMedic().getId(),
                                                    appointment.getAppointmentAt(), 
                                                    appointment.getId())) {
            throw new AppointmentConflictException("Medic already has an appointment at this time");
        }
        
        return appointmentDao.update(appointment);
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            throw new InvalidParameterException("Appointment ID cannot be null");
        }
        
        Appointment existingAppointment = appointmentDao.findById(id);
        if (existingAppointment == null) {
            throw new AppointmentNotFoundException("Appointment with ID " + id + " does not exist");
        }
        
        appointmentDao.delete(id);
    }


    private void validateAppointmentParameters(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason) {
        if (medic == null || medic.getId() == null) {
            throw new InvalidParameterException("Medic and medic ID cannot be null");
        }
        
        if (patient == null || patient.getId() == null) {
            throw new InvalidParameterException("Patient and patient ID cannot be null");
        }
        
        if (appointmentAt == null) {
            throw new InvalidParameterException("Appointment date and time cannot be null");
        }
        
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidParameterException("Appointment reason cannot be null or empty");
        }

    }
}
