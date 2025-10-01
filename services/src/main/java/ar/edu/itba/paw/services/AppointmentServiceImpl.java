package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.TimeSlotDto;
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
    private final MedicService medicService;

    @Autowired
    public AppointmentServiceImpl(final AppointmentDao appointmentDao, final ScheduleService scheduleService, final MedicService medicService) {
        this.medicService = medicService;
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
            LocalDateTime endDate, boolean isDescending, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        return appointmentDao.findAll(medicId, patientId, startDate, endDate, isDescending, page, pageSize);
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

        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, null, startOfDay, endOfDay, false, 1, 1000);
        return result.getItems();
    }

    @Transactional(readOnly = true)
    @Override
    public List<TimeSlotDto> getTimeSlotsAvailableByDate(UUID medicId, UUID patientId, LocalDate date) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        if (patientId == null) {
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        if (date == null) {
            throw new InvalidParameterException("Date cannot be null");
        }

        List<Schedule> medicSchedule = scheduleService.getMedicSchedulesForDay(medicId, date.getDayOfWeek());
        if(medicSchedule.isEmpty()) {
            return List.of();
        }

        List<Appointment> medicsAppointments = getMedicAppointmentsByDate(medicId, date);
        // Encontrar los appontments del paciente en ese dia, desde el horario del primer schedule hasta el horario del ultimo schedule
        List<Appointment> patientsAppointments = findAll(null, patientId,
                medicSchedule.getFirst().getStartTime().atDate(date),
                medicSchedule.getLast().getEndTime().atDate(date), false,
                1, 1000).getItems();

        long durationMinutes = toMinutes(medicService.getAppointmentDuration(medicId));
        if (durationMinutes <= 0) {
            throw new InvalidParameterException("Appointment duration must be positive");
        }

        // Build availability intervals for the day from schedules
        java.util.List<Interval> availability = new java.util.ArrayList<>();
        medicSchedule.stream()
                .sorted(java.util.Comparator.comparing(Schedule::getStartTime))
                .forEach(s -> {
                    LocalDateTime start = date.atTime(s.getStartTime());
                    LocalDateTime end = date.atTime(s.getEndTime());
                    if (end.isAfter(start)) {
                        availability.add(new Interval(start, end));
                    }
                });
        if (availability.isEmpty()) {
            return java.util.List.of();
        }

        // Build busy intervals from medic and patient appointments
        java.util.List<Interval> busy = new java.util.ArrayList<>();
        for (Appointment a : medicsAppointments) {
            LocalDateTime start = a.getAppointmentAt();
            LocalDateTime end = start.plusMinutes(toMinutes(a.getDuration()));
            busy.add(new Interval(start, end));
        }
        for (Appointment a : patientsAppointments) {
            LocalDateTime start = a.getAppointmentAt();
            LocalDateTime end = start.plusMinutes(toMinutes(a.getDuration()));
            busy.add(new Interval(start, end));
        }

        // Merge busy intervals to simplify sweep
        busy = mergeIntervals(busy);

        // Sweep availability blocks and collect free slots of fixed duration
        java.util.List<TimeSlotDto> result = new java.util.ArrayList<>();
        int j = 0; // pointer over busy
        for (Interval block : availability) {
            LocalDateTime t = block.start; // current probe inside availability

            // advance busy pointer to the first that may affect t
            while (j < busy.size() && !busy.get(j).end.isAfter(t)) {
                j++;
            }

            while (!t.plusMinutes(durationMinutes).isAfter(block.end)) {
                // keep busy pointer in sync
                while (j < busy.size() && !busy.get(j).end.isAfter(t)) {
                    j++;
                }

                boolean collided = (j < busy.size()) && overlaps(t, t.plusMinutes(durationMinutes), busy.get(j));
                if (collided) {
                    // jump to the end of the conflicting busy interval
                    t = busy.get(j).end;
                    continue;
                }

                // free slot
                LocalDateTime slotStart = t;
                LocalDateTime slotEnd = t.plusMinutes(durationMinutes);
                result.add(new TimeSlotDto(slotStart, slotEnd));

                // advance by duration (non-overlapping grid)
                t = t.plusMinutes(durationMinutes);
            }
        }

        return result;
    }

    // ==== Helpers for time-slot computation ====
    private static class Interval {
        final LocalDateTime start;
        final LocalDateTime end;
        Interval(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }
    }

    private static boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, Interval b) {
        // intervals treated as [start, end)
        return aStart.isBefore(b.end) && b.start.isBefore(aEnd);
    }

    private static java.util.List<Interval> mergeIntervals(java.util.List<Interval> intervals) {
        if (intervals.isEmpty()) return intervals;
        intervals.sort(java.util.Comparator.comparing(i -> i.start));
        java.util.List<Interval> out = new java.util.ArrayList<>();
        Interval cur = intervals.get(0);
        for (int i = 1; i < intervals.size(); i++) {
            Interval nxt = intervals.get(i);
            if (!nxt.start.isAfter(cur.end)) {
                // overlap or touch → merge
                LocalDateTime mergedEnd = nxt.end.isAfter(cur.end) ? nxt.end : cur.end;
                cur = new Interval(cur.start, mergedEnd);
            } else {
                out.add(cur);
                cur = nxt;
            }
        }
        out.add(cur);
        return out;
    }

    private static long toMinutes(LocalTime time) {
        return java.time.Duration.between(LocalTime.MIDNIGHT, time).toMinutes();
    }
}
