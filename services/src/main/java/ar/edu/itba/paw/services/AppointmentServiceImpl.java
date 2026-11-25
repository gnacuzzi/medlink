package ar.edu.itba.paw.services;

import java.util.function.Predicate;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CancelAppointmentCommand;
import ar.edu.itba.paw.interfaces.CreateAppointmentCommand;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.AppointmentFilter;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.TimeSlotDto;
import ar.edu.itba.paw.model.exceptions.AppointmentConflictException;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidAppointmentTimeException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private final AppointmentDao appointmentDao;
    private final ScheduleService scheduleService;
    private final MedicService medicService;
    private final EmailService emailService;

    @Autowired
    public AppointmentServiceImpl(final AppointmentDao appointmentDao, final ScheduleService scheduleService, final MedicService medicService, final EmailService emailService) {
        this.medicService = medicService;
        this.appointmentDao = appointmentDao;
        this.scheduleService = scheduleService;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Appointment> findById(UUID id) {
        LOGGER.info("Finding appointment by ID: {}", id);
        if (id == null) {
            LOGGER.error("Attempted to find appointment with null ID");
            throw new InvalidParameterException("Appointment ID cannot be null");
        }
        Optional<Appointment> appointmentOpt = appointmentDao.findById(id);
        if (appointmentOpt.isPresent()) {
            LOGGER.info("Successfully found appointment with ID: {} for patient: {}", id, appointmentOpt.get().getPatient().getId());
        } else {
            LOGGER.warn("Appointment not found with ID: {}", id);
        }
        return appointmentOpt;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Appointment> findById(final UUID id, final AuthenticatedActor actor) {
        ClinicalDataAuthorization.requireActor(actor);
        if (id == null) {
            throw new InvalidParameterException("Appointment ID cannot be null");
        }
        final Optional<Appointment> appointment = appointmentDao.findDetailById(id);
        appointment.ifPresent(value -> ClinicalDataAuthorization.requireAccess(
                value.getPatient().getId(), value.getMedic().getId(), actor));
        return appointment;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Appointment> findAll(final AppointmentFilter filter) {
        if (filter == null) {
            throw new InvalidParameterException("Appointment filter cannot be null");
        }

        AppointmentFilter normalizedFilter = normalizeFilter(filter);

        LOGGER.info(
                "Finding appointments - medicId: {}, patientId: {}, from: {}, to: {}, status: {}, descending: {}, page: {}, pageSize: {}",
                normalizedFilter.getMedicId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getFrom(),
                normalizedFilter.getTo(),
                normalizedFilter.getStatus(),
                normalizedFilter.isDescending(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize()
        );

        PaginatedResult<Appointment> result = appointmentDao.findAll(
                normalizedFilter.getMedicId(),
                normalizedFilter.getPatientId(),
                normalizedFilter.getFrom(),
                normalizedFilter.getTo(),
                normalizedFilter.isDescending(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize()
        );
        LOGGER.info("Found {} appointments", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Appointment> findAll(final AppointmentFilter filter,
                                                 final AuthenticatedActor actor) {
        if (filter == null) {
            throw new InvalidParameterException("Appointment filter cannot be null");
        }
        final UUID patientId = ClinicalDataAuthorization.scope(
                filter.getPatientId(), actor, AuthenticatedActor.Role.PATIENT);
        final UUID medicId = ClinicalDataAuthorization.scope(
                filter.getMedicId(), actor, AuthenticatedActor.Role.MEDIC);
        return findAll(new AppointmentFilter(medicId, patientId, filter.getFrom(), filter.getTo(),
                filter.getStatus(), filter.isDescending(), filter.getPage(), filter.getPageSize()));
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate,
            LocalDateTime endDate, boolean isDescending, int page, int pageSize) {
        return findAll(new AppointmentFilter(
                medicId,
                patientId,
                startDate,
                endDate,
                null,
                isDescending,
                page,
                pageSize
        ));
    }

    private AppointmentFilter normalizeFilter(final AppointmentFilter filter) {
        int page = filter.getPage();
        int pageSize = filter.getPageSize();

        if (page < PaginationConstants.MIN_PAGE) {
            LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }

        AppointmentFilter normalized = filter.withPagination(page, pageSize);
        if (normalized.getStatus() == null) {
            return normalized;
        }

        LocalDateTime now = LocalDateTime.now();
        if (normalized.getStatus() == AppointmentFilter.Status.SCHEDULED && normalized.getFrom() == null) {
            return normalized.withRange(now, normalized.getTo());
        }
        if (normalized.getStatus() == AppointmentFilter.Status.COMPLETED && normalized.getTo() == null) {
            return normalized.withRange(normalized.getFrom(), now);
        }
        return normalized;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Medic> findMedicsByPatient(UUID patientId, String specialty, String licenseNumber,
                                                      int page, int pageSize) {
        if (page < PaginationConstants.MIN_PAGE) {
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }
        return appointmentDao.findMedicsByPatient(patientId, specialty, licenseNumber, page, pageSize);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Patient> findPatientsByMedic(UUID medicId, String name, String affiliateNumber, String idNumber, String coverageName, String medicEmail,
                                                        int page, int pageSize) {
        if (page < PaginationConstants.MIN_PAGE) {
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }
        return appointmentDao.findPatientsByMedic(medicId, name, affiliateNumber, idNumber, coverageName, medicEmail, page, pageSize);
    }

    @Transactional
    @Override
    public Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        LOGGER.info("=== APPOINTMENT SERVICE CREATE METHOD CALLED ===");
        LOGGER.info("Creating appointment - medicId: {}, patientId: {}, appointmentAt: {}", medicId, patientId, appointmentAt);
        validateAppointmentParameters(medicId, patientId, appointmentAt, reason);

        if (appointmentAt.isBefore(LocalDateTime.now())) {
            LOGGER.error("Attempted to schedule appointment in the past: {}", appointmentAt);
            throw new InvalidAppointmentTimeException("Cannot schedule appointments in the past");
        }

        DayOfWeek dayOfWeek = appointmentAt.getDayOfWeek();
        LocalTime timeOfDay = appointmentAt.toLocalTime();

        if (!scheduleService.isMedicAvailable(medicId, dayOfWeek, timeOfDay)) {
            LOGGER.warn("Medic {} is not available at requested time: {} {}", medicId, dayOfWeek, timeOfDay);
            throw new InvalidAppointmentTimeException(
                    "Medic is not available at the requested time according to their schedule");
        }

        if (appointmentDao.hasConflictingAppointment(medicId, appointmentAt, null)) {
            LOGGER.warn("Appointment conflict detected for medic {} at time {}", medicId, appointmentAt);
            throw new AppointmentConflictException("Medic already has an appointment at this time");
        }

        Appointment appointment = appointmentDao.create(medicId, patientId, appointmentAt, reason);
        LOGGER.info("Successfully created appointment with ID: {} for medic: {} and patient: {}", 
                   appointment.getId(), medicId, patientId);
        
        LOGGER.info("=== STARTING EMAIL PROCESS ===");
        LOGGER.info("Appointment details - ID: {}, Patient: {}, Medic: {}", 
                   appointment.getId(), 
                   appointment.getPatient() != null ? appointment.getPatient().getId() : "null",
                   appointment.getMedic() != null ? appointment.getMedic().getId() : "null");
        
        // Send email notification to both patient and medic
        String patientEmail = null;
        String patientLocale = null;
        if (appointment != null && appointment.getPatient() != null && appointment.getPatient().getUser() != null) {
            patientEmail = appointment.getPatient().getEmail();
            patientLocale = appointment.getPatient().getUser().getLocale();
            LOGGER.info("Patient email found: {}, locale: {}", patientEmail, patientLocale);
        } else {
            LOGGER.warn("Patient or patient user is null");
        }
        if (patientEmail != null) {
            LOGGER.info("Sending appointment created email to patient: {}", patientEmail);
            try {
                emailService.sendAppointmentCreatedEmail(patientEmail, appointment, patientLocale);
                LOGGER.info("Email sent successfully to patient: {}", patientEmail);
            } catch (Exception e) {
                LOGGER.error("Error sending email to patient: {}", e.getMessage(), e);
            }
        } else {
            LOGGER.warn("Could not send appointment created email - patient email not available for appointment: {}", appointment.getId());
        }

        String medicEmail = null;
        String medicLocale = null;
        if (appointment != null && appointment.getMedic() != null && appointment.getMedic().getUser() != null) {
            medicEmail = appointment.getMedic().getEmail();
            medicLocale = appointment.getMedic().getUser().getLocale();
            LOGGER.info("Medic email found: {}, locale: {}", medicEmail, medicLocale);
        } else {
            LOGGER.warn("Medic or medic user is null");
        }
        if (medicEmail != null) {
            LOGGER.info("Sending appointment created email to medic: {}", medicEmail);
            try {
                emailService.sendAppointmentCreatedEmailToMedic(medicEmail, appointment, medicLocale);
                LOGGER.info("Email sent successfully to medic: {}", medicEmail);
            } catch (Exception e) {
                LOGGER.error("Error sending email to medic: {}", e.getMessage(), e);
            }
        } else {
            LOGGER.warn("Could not send appointment created email - medic email not available for appointment: {}", appointment.getId());
        }
        
        LOGGER.info("=== EMAIL PROCESS COMPLETED ===");
        
        return appointment;
    }

    @Transactional
    @Override
    public Appointment create(final CreateAppointmentCommand command, final AuthenticatedActor actor) {
        if (command == null) {
            throw new InvalidParameterException("Appointment command cannot be null");
        }
        validateActorOwnsPayload(actor, command.getMedicId(), command.getPatientId());
        final String reason = command.getReason() == null ? null : command.getReason().trim();
        return create(command.getMedicId(), command.getPatientId(), command.getAppointmentAt(), reason);
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        LOGGER.info("Deleting appointment with ID: {}", id);
        if (id == null) {
            LOGGER.error("Attempted to delete appointment with null ID");
            throw new InvalidParameterException("Appointment ID cannot be null");
        }

        Optional<Appointment> existingAppointmentOpt = appointmentDao.findById(id);
        if (!existingAppointmentOpt.isPresent()) {
            LOGGER.warn("Attempted to delete non-existent appointment with ID: {}", id);
            throw new AppointmentNotFoundException("Appointment with ID " + id + " does not exist");
        }

        appointmentDao.delete(id);
        LOGGER.info("Successfully deleted appointment with ID: {}", id);
    }

    @Transactional
    @Override
    public void cancel(final CancelAppointmentCommand command, final AuthenticatedActor actor,
            final Predicate<LocalDateTime> versionMatches) {
        if (command == null || command.getAppointmentId() == null) {
            throw new InvalidParameterException("Appointment ID cannot be null");
        }
        if (command.getRequestedTransition() != CancelAppointmentCommand.Transition.CANCELLED) {
            throw new InvalidParameterException("Only the CANCELLED status transition is supported");
        }
        if (actor == null) {
            throw new ForbiddenOperationException();
        }

        final Appointment appointment = appointmentDao.findByIdForUpdate(command.getAppointmentId())
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment with ID " + command.getAppointmentId() + " does not exist"));

        validateActorOwnsPayload(actor, appointment.getMedic().getId(), appointment.getPatient().getId());
        if (!versionMatches.test(appointment.getUpdatedAt())) {
            throw new StaleResourceException();
        }
        if (!appointment.getAppointmentAt().isAfter(LocalDateTime.now())) {
            throw new ForbiddenOperationException("Past appointments cannot be cancelled");
        }

        appointmentDao.delete(command.getAppointmentId());
    }

    private void validateActorOwnsPayload(final AuthenticatedActor actor,
                                          final UUID medicId,
                                          final UUID patientId) {
        if (actor == null) {
            throw new ForbiddenOperationException();
        }
        final boolean ownsPayload = actor.getRole() == AuthenticatedActor.Role.MEDIC
                ? actor.getRoleId().equals(medicId)
                : actor.getRole() == AuthenticatedActor.Role.PATIENT && actor.getRoleId().equals(patientId);
        if (!ownsPayload) {
            throw new ForbiddenOperationException();
        }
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

    private static LocalDateTime roundUpToGrid(LocalDateTime t, long stepMinutes) {
        if (stepMinutes <= 0)
            return t;
        long minuteOfDay = t.getHour() * 60L + t.getMinute();
        long rem = minuteOfDay % stepMinutes;
        if (rem == 0)
            return t.withSecond(0).withNano(0);
        long delta = stepMinutes - rem;
        return t.plusMinutes(delta).withSecond(0).withNano(0);
    }

    private static LocalTime[] minStartMaxEnd(List<Schedule> schedules) {
        LocalTime minStart = schedules.stream().map(Schedule::getStartTime)
                .min(LocalTime::compareTo).orElse(LocalTime.MIN);
        LocalTime maxEnd = schedules.stream().map(Schedule::getEndTime)
                .max(LocalTime::compareTo).orElse(LocalTime.MAX);
        return new LocalTime[] { minStart, maxEnd };
    }

    @Transactional(readOnly = true)
    @Override
    public List<TimeSlotDto> getTimeSlotsAvailableByDate(UUID medicId, UUID patientId, LocalDate date) {
        LOGGER.info("Getting available time slots for medicId: {}, patientId: {}, date: {}", medicId, patientId, date);
        if (medicId == null) {
            LOGGER.error("Attempted to get time slots with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        if (patientId == null) {
            LOGGER.error("Attempted to get time slots with null patient ID");
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        if (date == null) {
            LOGGER.error("Attempted to get time slots with null date");
            throw new InvalidParameterException("Date cannot be null");
        }

        List<Schedule> medicSchedule = scheduleService.getMedicSchedulesForDay(medicId, date.getDayOfWeek());
        if (medicSchedule.isEmpty()) {
            LOGGER.info("No schedule found for medic {} on {}, returning empty time slots", medicId,
                    date.getDayOfWeek());
            return List.of();
        }

        medicSchedule = medicSchedule.stream()
                .sorted(Comparator.comparing(Schedule::getStartTime))
                .toList();

        LocalTime[] bounds = minStartMaxEnd(medicSchedule);
        LocalDateTime patientFrom = date.atTime(bounds[0]);
        LocalDateTime patientTo = date.atTime(bounds[1]);

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);
        List<Appointment> medicsAppointments = appointmentDao.findInRange(medicId, null, startOfDay, endOfDay, false);
        List<Appointment> patientsAppointments = appointmentDao.findInRange(null, patientId, patientFrom, patientTo, false);

        long durationMinutes = toMinutes(medicService.getAppointmentDuration(medicId));
        if (durationMinutes <= 0) {
            LOGGER.error("Invalid appointment duration {} for medic {}", durationMinutes, medicId);
            throw new InvalidParameterException("Appointment duration must be positive");
        }

        List<Interval> availability = new ArrayList<>();
        for (Schedule s : medicSchedule) {
            LocalDateTime start = date.atTime(s.getStartTime());
            LocalDateTime end = date.atTime(s.getEndTime());
            if (end.isAfter(start)) {
                availability.add(new Interval(start, end));
            }
        }
        if (availability.isEmpty()) {
            LOGGER.info("No valid availability intervals found for medic {} on {}", medicId, date);
            return List.of();
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));
        LocalDateTime algo = LocalDateTime.now();
        LOGGER.info("Current time (UTC): {} - Local time: {}", now, algo);
        if (date.isEqual(now.toLocalDate())) {
            LocalDateTime floor = roundUpToGrid(now.withSecond(0).withNano(0), durationMinutes);
            List<Interval> clipped = new ArrayList<>();
            for (Interval block : availability) {
                LocalDateTime start = block.start.isBefore(floor) ? floor : block.start;
                if (block.end.isAfter(start)) {
                    clipped.add(new Interval(start, block.end));
                }
            }
            availability = clipped;
            if (availability.isEmpty()) {
                LOGGER.info("All availability is in the past for today ({}) after clipping at {}", date, floor);
                return List.of();
            }
        }

        List<Interval> busy = new ArrayList<>();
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
        busy = mergeIntervals(busy);

        List<TimeSlotDto> result = new ArrayList<>();
        int j = 0;
        for (Interval block : availability) {
            LocalDateTime t = block.start;

            while (j < busy.size() && !busy.get(j).end.isAfter(t))
                j++;

            while (!t.plusMinutes(durationMinutes).isAfter(block.end)) {
                while (j < busy.size() && !busy.get(j).end.isAfter(t))
                    j++;

                boolean collided = (j < busy.size()) && overlaps(t, t.plusMinutes(durationMinutes), busy.get(j));
                if (collided) {
                    t = busy.get(j).end;
                    continue;
                }

                result.add(new TimeSlotDto(t, t.plusMinutes(durationMinutes)));
                t = t.plusMinutes(durationMinutes);
            }
        }

        LOGGER.info("Found {} available time slots for medic {} and patient {} on {}", result.size(), medicId,
                patientId, date);
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public List<AppointmentAvailabilityDay> getAvailability(final UUID medicId,
                                                            final UUID patientId,
                                                            final LocalDate startDate,
                                                            final int days,
                                                            final AuthenticatedActor actor) {
        if (medicId == null || patientId == null || startDate == null || days < 1 || days > 30) {
            throw new InvalidParameterException("Medic, patient, start date and between 1 and 30 days are required");
        }
        validateActorOwnsPayload(actor, medicId, patientId);

        final LocalDate endDate = startDate.plusDays(days - 1L);
        final LocalDateTime rangeStart = startDate.atStartOfDay();
        final LocalDateTime rangeEnd = endDate.atTime(23, 59, 59);
        final List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
        final Map<DayOfWeek, List<Schedule>> schedulesByDay = schedules.stream()
                .collect(Collectors.groupingBy(Schedule::getWeekday));
        final List<Appointment> medicAppointments = appointmentDao.findInRange(
                medicId, null, rangeStart, rangeEnd, false);
        final List<Appointment> patientAppointments = appointmentDao.findInRange(
                null, patientId, rangeStart, rangeEnd, false);
        final long durationMinutes = toMinutes(medicService.getAppointmentDuration(medicId));
        if (durationMinutes <= 0) {
            throw new InvalidParameterException("Appointment duration must be positive");
        }

        final List<AppointmentAvailabilityDay> result = new ArrayList<>(days);
        for (int offset = 0; offset < days; offset++) {
            final LocalDate date = startDate.plusDays(offset);
            final List<Schedule> daySchedules = schedulesByDay.getOrDefault(date.getDayOfWeek(), Collections.emptyList());
            result.add(new AppointmentAvailabilityDay(
                    date,
                    calculateSlots(date, daySchedules, medicAppointments, patientAppointments, durationMinutes)
            ));
        }
        return result;
    }

    private List<TimeSlotDto> calculateSlots(final LocalDate date,
                                              final List<Schedule> schedules,
                                              final List<Appointment> medicAppointments,
                                              final List<Appointment> patientAppointments,
                                              final long durationMinutes) {
        List<Interval> availability = schedules.stream()
                .sorted(Comparator.comparing(Schedule::getStartTime))
                .map(schedule -> new Interval(date.atTime(schedule.getStartTime()), date.atTime(schedule.getEndTime())))
                .filter(interval -> interval.end.isAfter(interval.start))
                .collect(Collectors.toCollection(ArrayList::new));
        if (availability.isEmpty()) {
            return Collections.emptyList();
        }

        final LocalDateTime now = LocalDateTime.now();
        if (date.isEqual(now.toLocalDate())) {
            final LocalDateTime floor = roundUpToGrid(now.withSecond(0).withNano(0), durationMinutes);
            availability = availability.stream()
                    .map(block -> new Interval(block.start.isBefore(floor) ? floor : block.start, block.end))
                    .filter(block -> block.end.isAfter(block.start))
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        final List<Interval> busy = new ArrayList<>();
        addBusyIntervalsForDate(busy, medicAppointments, date);
        addBusyIntervalsForDate(busy, patientAppointments, date);
        final List<Interval> mergedBusy = mergeIntervals(busy);

        final List<TimeSlotDto> slots = new ArrayList<>();
        for (Interval block : availability) {
            LocalDateTime time = block.start;
            int busyIndex = 0;
            while (!time.plusMinutes(durationMinutes).isAfter(block.end)) {
                while (busyIndex < mergedBusy.size() && !mergedBusy.get(busyIndex).end.isAfter(time)) {
                    busyIndex++;
                }
                if (busyIndex < mergedBusy.size()
                        && overlaps(time, time.plusMinutes(durationMinutes), mergedBusy.get(busyIndex))) {
                    time = mergedBusy.get(busyIndex).end;
                } else {
                    slots.add(new TimeSlotDto(time, time.plusMinutes(durationMinutes)));
                    time = time.plusMinutes(durationMinutes);
                }
            }
        }
        return slots;
    }

    private void addBusyIntervalsForDate(final List<Interval> target,
                                         final List<Appointment> appointments,
                                         final LocalDate date) {
        appointments.stream()
                .filter(appointment -> appointment.getAppointmentAt().toLocalDate().equals(date))
                .forEach(appointment -> target.add(new Interval(
                        appointment.getAppointmentAt(),
                        appointment.getAppointmentAt().plusMinutes(toMinutes(appointment.getDuration()))
                )));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByPatientUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking patient ownership for appointment {}", appointmentId);
            return false;
        }
        boolean owned = appointmentDao.isOwnedByPatientUsername(appointmentId, username);
        LOGGER.debug("Ownership check (patient) for appointment {} and user {}: {}", appointmentId, username, owned);
        return owned;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isOwnedByMedicUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking medic ownership for appointment {}", appointmentId);
            return false;
        }
        boolean owned = appointmentDao.isOwnedByMedicUsername(appointmentId, username);
        LOGGER.debug("Ownership check (medic) for appointment {} and user {}: {}", appointmentId, username, owned);
        return owned;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canCancelByPatientUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking patient cancellation permission for appointment {}", appointmentId);
            return false;
        }

        // First check if patient owns the appointment
        if (!appointmentDao.isOwnedByPatientUsername(appointmentId, username)) {
            LOGGER.debug("Patient {} does not own appointment {}", username, appointmentId);
            return false;
        }

        // Check if appointment is not in the past
        Optional<Appointment> appointmentOpt = appointmentDao.findById(appointmentId);
        if (!appointmentOpt.isPresent()) {
            LOGGER.warn("Appointment {} not found for cancellation permission check", appointmentId);
            return false;
        }
        Appointment appointment = appointmentOpt.get();

        boolean canCancel = appointment.getAppointmentAt().isAfter(LocalDateTime.now());
        LOGGER.debug("Patient {} can cancel appointment {}: {}", username, appointmentId, canCancel);
        return canCancel;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canCancelByMedicUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking medic cancellation permission for appointment {}", appointmentId);
            return false;
        }

        // First check if medic owns the appointment
        if (!appointmentDao.isOwnedByMedicUsername(appointmentId, username)) {
            LOGGER.debug("Medic {} does not own appointment {}", username, appointmentId);
            return false;
        }

        // Check if appointment is not in the past
        Optional<Appointment> appointmentOpt = appointmentDao.findById(appointmentId);
        if (!appointmentOpt.isPresent()) {
            LOGGER.warn("Appointment {} not found for cancellation permission check", appointmentId);
            return false;
        }
        Appointment appointment = appointmentOpt.get();

        boolean canCancel = appointment.getAppointmentAt().isAfter(LocalDateTime.now());
        LOGGER.debug("Medic {} can cancel appointment {}: {}", username, appointmentId, canCancel);
        return canCancel;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasAppointmentWithMedic(UUID patientId, String medicUsername) {
        if (patientId == null || medicUsername == null || medicUsername.isBlank()) {
            LOGGER.warn("Invalid parameters when checking medic access to patient {}", patientId);
            return false;
        }
        boolean hasHistory = appointmentDao.hasAppointmentBetweenMedicAndPatient(patientId, medicUsername);
        LOGGER.debug("Medic {} has appointment history with patient {}: {}", medicUsername, patientId, hasHistory);
        return hasHistory;
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingAppointmentsByMedic(UUID medicId) {
        if (medicId == null) {
            LOGGER.warn("Medic ID cannot be null when counting pending appointments");
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        long count = appointmentDao.countPendingAppointmentsByMedic(medicId);
        LOGGER.debug("Medic {} has {} pending appointments", medicId, count);
        return count;
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingAppointmentsByPatient(UUID patientId) {
        if (patientId == null) {
            LOGGER.warn("Patient ID cannot be null when counting pending appointments");
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        long count = appointmentDao.countPendingAppointmentsByPatient(patientId);
        LOGGER.debug("Patient {} has {} pending appointments", patientId, count);
        return count;
    }

    @Transactional(readOnly = true)
    @Override
    public long countUniqueMedicsByPatient(UUID patientId) {
        if (patientId == null) {
            LOGGER.warn("Patient ID cannot be null when counting unique medics");
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        long count = appointmentDao.countUniqueMedicsByPatient(patientId);
        LOGGER.debug("Patient {} has had appointments with {} unique medics", patientId, count);
        return count;
    }

    @Transactional(readOnly = true)
    @Override
    public long countUniquePatientsByMedic(UUID medicId) {
        if (medicId == null) {
            LOGGER.warn("Medic ID cannot be null when counting unique patients");
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        long count = appointmentDao.countUniquePatientsByMedic(medicId);
        LOGGER.debug("Medic {} has had appointments with {} unique patients", medicId, count);
        return count;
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
