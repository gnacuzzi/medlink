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
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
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

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate,
            LocalDateTime endDate, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findAll(medicId, patientId, startDate, endDate, page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Medic> findMedicsByPatient(UUID patientId, String specialty, String licenseNumber,
                                                      int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findMedicsByPatient(patientId, specialty, licenseNumber, page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Patient> findPatientsByMedic(UUID medicId, String affiliateNumber, String idNumber, String coverageName, String medicEmail,
                                                        int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findPatientsByMedic(medicId, affiliateNumber, idNumber, coverageName, medicEmail, page, pageSize);
    }

    @Transactional
    @Override
    public Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        validateAppointmentParameters(medicId, patientId, appointmentAt, reason);

        if (appointmentAt.isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Cannot schedule appointments in the past");
        }

        DayOfWeek dayOfWeek = appointmentAt.getDayOfWeek();
        LocalTime timeOfDay = appointmentAt.toLocalTime();

        if (!scheduleService.isMedicAvailable(medicId, dayOfWeek, timeOfDay)) {
            throw new InvalidAppointmentTimeException(
                    "Medic is not available at the requested time according to their schedule");
        }

        if (appointmentDao.hasConflictingAppointment(medicId, appointmentAt, null)) {
            throw new AppointmentConflictException("Medic already has an appointment at this time");
        }

        return appointmentDao.create(medicId, patientId, appointmentAt, reason);
    }

    @Transactional
    @Override
    public Appointment update(Appointment appointment) {
        if (appointment == null || appointment.getId() == null) {
            throw new InvalidParameterException("Appointment and appointment ID cannot be null");
        }

        Appointment existingAppointment = appointmentDao.findById(appointment.getId());
        if (existingAppointment == null) {
            throw new AppointmentNotFoundException("Appointment with ID " + appointment.getId() + " does not exist");
        }

        validateAppointmentParameters(appointment.getMedic().getId(), appointment.getPatient().getId(),
                appointment.getAppointmentAt(), appointment.getReason());

        if (appointment.getAppointmentAt().isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Cannot schedule appointments in the past");
        }

        DayOfWeek dayOfWeek = appointment.getAppointmentAt().getDayOfWeek();
        LocalTime timeOfDay = appointment.getAppointmentAt().toLocalTime();

        if (!scheduleService.isMedicAvailable(appointment.getMedic().getId(), dayOfWeek, timeOfDay)) {
            throw new InvalidAppointmentTimeException(
                    "Medic is not available at the requested time according to their schedule");
        }

        if (appointmentDao.hasConflictingAppointment(appointment.getMedic().getId(),
                appointment.getAppointmentAt(),
                appointment.getId())) {
            throw new AppointmentConflictException("Medic already has an appointment at this time");
        }

        return appointmentDao.update(appointment);
    }

    @Transactional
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

    private void validateAppointmentParameters(UUID medicId, UUID patientId, LocalDateTime appointmentAt,
            String reason) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic and medic ID cannot be null");
        }

        if (patientId == null) {
            throw new InvalidParameterException("Patient and patient ID cannot be null");
        }

        if (appointmentAt == null) {
            throw new InvalidParameterException("Appointment date and time cannot be null");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidParameterException("Appointment reason cannot be null or empty");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public List<Appointment> getMedicAppointmentsByDate(UUID medicId, LocalDate date) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        if (date == null) {
            throw new InvalidParameterException("Date cannot be null");
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, null, startOfDay, endOfDay, 1, 1000);
        return result.getItems();
    }

}
