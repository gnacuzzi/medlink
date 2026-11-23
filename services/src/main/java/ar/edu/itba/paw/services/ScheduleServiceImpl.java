package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CreateSchedulesCommand;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ScheduleConflictException;
import ar.edu.itba.paw.model.exceptions.ScheduleNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScheduleServiceImpl.class);
    private static final Duration MINIMUM_SCHEDULE_DURATION = Duration.ofMinutes(30);

    private final ScheduleDao scheduleDao;
    private final MedicDao medicDao;

    @Autowired
    public ScheduleServiceImpl(final ScheduleDao scheduleDao, final MedicDao medicDao) {
        this.scheduleDao = scheduleDao;
        this.medicDao = medicDao;
    }

    @Transactional
    @Override
    public Optional<Schedule> findById(UUID id) {
        LOGGER.info("Finding schedule by ID: {}", id);
        if (id == null) {
            LOGGER.error("Attempted to find schedule with null ID");
            return Optional.empty();
        }
        Optional<Schedule> schedule = scheduleDao.findById(id);
        if (schedule.isPresent()) {
            LOGGER.info("Found schedule with ID: {}, medic: {}, day: {}, time: {}-{}",
                    id, schedule.get().getMedicId(), schedule.get().getWeekday(), schedule.get().getStartTime(),
                    schedule.get().getEndTime());
        } else {
            LOGGER.warn("Schedule not found with ID: {}", id);
        }
        return schedule;
    }

    @Transactional
    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        LOGGER.info("Getting all schedules for medic: {}", medicId);
        if (medicId == null) {
            LOGGER.error("Attempted to get schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        List<Schedule> schedules = scheduleDao.findByMedicId(medicId);
        LOGGER.info("Found {} schedules for medic: {}", schedules.size(), medicId);
        return schedules;
    }

    @Transactional
    @Override
    public List<Schedule> getMedicSchedulesForDay(UUID medicId, DayOfWeek weekday) {
        LOGGER.info("Getting schedules for medic: {} on weekday: {}", medicId, weekday);
        if (medicId == null) {
            LOGGER.error("Attempted to get schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        if (weekday == null) {
            LOGGER.error("Attempted to get schedules with null weekday");
            throw new InvalidParameterException("Weekday cannot be null");
        }
        List<Schedule> schedules = scheduleDao.findByMedicIdAndWeekday(medicId, weekday);
        LOGGER.info("Found {} schedules for medic: {} on {}", schedules.size(), medicId, weekday);
        return schedules;
    }

    @Transactional
    @Override
    public List<Schedule> createSchedules(final CreateSchedulesCommand command, final String actorUsername) {
        if (command == null) {
            throw new InvalidParameterException("Schedule data cannot be null");
        }
        if (actorUsername == null || actorUsername.trim().isEmpty()) {
            throw new ForbiddenOperationException();
        }

        final UUID medicId = command.getMedicId();
        final List<DayOfWeek> weekdays = command.getWeekdays();
        final LocalTime startTime = command.getStartTime();
        final LocalTime endTime = command.getEndTime();
        LOGGER.info("Creating {} schedules for medic: {} from {} to {}", weekdays != null ? weekdays.size() : 0,
                medicId, startTime, endTime);

        if (medicId == null) {
            LOGGER.error("Attempted to create schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        if (weekdays == null || weekdays.isEmpty()) {
            LOGGER.error("Attempted to create schedules with null or empty weekdays list");
            throw new InvalidParameterException("Weekdays list cannot be null or empty");
        }

        if (startTime == null) {
            LOGGER.error("Attempted to create schedules with null start time");
            throw new InvalidParameterException("Start time cannot be null");
        }

        if (endTime == null) {
            LOGGER.error("Attempted to create schedules with null end time");
            throw new InvalidParameterException("End time cannot be null");
        }

        validateTimeLogic(startTime, endTime);

        final Medic actor = medicDao.findByEmail(actorUsername)
                .orElseThrow(ForbiddenOperationException::new);
        if (!actor.getId().equals(medicId)) {
            throw new ForbiddenOperationException("A medic cannot create schedules for another medic");
        }

        // Check for conflicts with existing schedules
        for (DayOfWeek weekday : weekdays) {
            if (scheduleDao.hasTimeConflict(medicId, weekday, startTime, endTime, null)) {
                LOGGER.warn("Schedule conflict detected for medic: {} on {} from {} to {}", medicId, weekday, startTime,
                        endTime);
                throw new ScheduleConflictException("Schedule conflicts with existing schedule for " + weekday);
            }
        }

        // Create all schedules in a single transaction
        List<Schedule> createdSchedules = new java.util.ArrayList<>();
        for (DayOfWeek weekday : weekdays) {
            Schedule createdSchedule = createMergingAdjacent(medicId, weekday, startTime, endTime);
            createdSchedules.add(createdSchedule);
            LOGGER.info("Created schedule with ID: {} for medic: {} on {} from {} to {}",
                    createdSchedule.getId(), medicId, weekday,
                    createdSchedule.getStartTime(), createdSchedule.getEndTime());
        }

        LOGGER.info("Successfully created {} schedules for medic: {}", createdSchedules.size(), medicId);
        return createdSchedules;
    }

    private Schedule createMergingAdjacent(final UUID medicId,
                                           final DayOfWeek weekday,
                                           final LocalTime startTime,
                                           final LocalTime endTime) {
        final List<Schedule> daySchedules = new ArrayList<>(scheduleDao.findByMedicIdAndWeekday(medicId, weekday));
        final List<Schedule> adjacentSchedules = new ArrayList<>();
        LocalTime mergedStart = startTime;
        LocalTime mergedEnd = endTime;

        Optional<Schedule> previous = takeScheduleEndingAt(daySchedules, mergedStart);
        while (previous.isPresent()) {
            adjacentSchedules.add(previous.get());
            mergedStart = previous.get().getStartTime();
            previous = takeScheduleEndingAt(daySchedules, mergedStart);
        }

        Optional<Schedule> next = takeScheduleStartingAt(daySchedules, mergedEnd);
        while (next.isPresent()) {
            adjacentSchedules.add(next.get());
            mergedEnd = next.get().getEndTime();
            next = takeScheduleStartingAt(daySchedules, mergedEnd);
        }

        if (adjacentSchedules.isEmpty()) {
            return scheduleDao.create(medicId, weekday, startTime, endTime);
        }

        final Schedule kept = adjacentSchedules.stream()
                .min(Comparator.comparing(Schedule::getStartTime))
                .orElseThrow(IllegalStateException::new);
        for (Schedule absorbed : adjacentSchedules) {
            if (!absorbed.getId().equals(kept.getId())) {
                scheduleDao.delete(absorbed.getId());
            }
        }
        LOGGER.info("Merging new interval {}-{} on {} with {} adjacent schedules into {}-{}",
                startTime, endTime, weekday, adjacentSchedules.size(), mergedStart, mergedEnd);
        return scheduleDao.update(kept.getId(), weekday, mergedStart, mergedEnd);
    }

    private Optional<Schedule> takeScheduleEndingAt(final List<Schedule> schedules, final LocalTime time) {
        return takeFirstMatching(schedules, schedule -> schedule.getEndTime().equals(time));
    }

    private Optional<Schedule> takeScheduleStartingAt(final List<Schedule> schedules, final LocalTime time) {
        return takeFirstMatching(schedules, schedule -> schedule.getStartTime().equals(time));
    }

    private Optional<Schedule> takeFirstMatching(final List<Schedule> schedules, final Predicate<Schedule> condition) {
        final Iterator<Schedule> iterator = schedules.iterator();
        while (iterator.hasNext()) {
            final Schedule schedule = iterator.next();
            if (condition.test(schedule)) {
                iterator.remove();
                return Optional.of(schedule);
            }
        }
        return Optional.empty();
    }

    @Transactional
    @Override
    public Schedule updateSchedule(UUID scheduleId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        LOGGER.info("Updating schedule with ID: {} to {} from {} to {}", scheduleId, weekday, startTime, endTime);
        if (scheduleId == null) {
            LOGGER.error("Attempted to update schedule with null ID");
            throw new InvalidParameterException("Schedule ID cannot be null");
        }

        Optional<Schedule> existingScheduleOpt = findById(scheduleId);
        if (!existingScheduleOpt.isPresent()) {
            LOGGER.warn("Schedule not found with ID: {}", scheduleId);
            throw new ScheduleNotFoundException("Schedule with ID " + scheduleId + " not found");
        }

        Schedule existingSchedule = existingScheduleOpt.get();

        validateScheduleParameters(existingSchedule.getMedicId(), weekday, startTime, endTime);

        validateTimeLogic(startTime, endTime);

        if (scheduleDao.hasTimeConflict(existingSchedule.getMedicId(), weekday, startTime, endTime, scheduleId)) {
            LOGGER.warn("Schedule update conflict detected for schedule: {} on {} from {} to {}", scheduleId, weekday,
                    startTime, endTime);
            throw new ScheduleConflictException("Schedule conflicts with existing schedule for " + weekday);
        }

        Schedule updatedSchedule = scheduleDao.update(scheduleId, weekday, startTime, endTime);
        LOGGER.info("Successfully updated schedule with ID: {}", scheduleId);
        return updatedSchedule;
    }

    @Transactional
    @Override
    public void deleteSchedule(final UUID scheduleId, final String actorUsername) {
        LOGGER.info("Deleting schedule with ID: {}", scheduleId);
        if (scheduleId == null) {
            LOGGER.error("Attempted to delete schedule with null ID");
            throw new InvalidParameterException("Schedule ID cannot be null");
        }
        if (actorUsername == null || actorUsername.trim().isEmpty()) {
            throw new ForbiddenOperationException();
        }

        final Schedule existingSchedule = scheduleDao.findById(scheduleId).orElse(null);
        if (existingSchedule == null) {
            LOGGER.warn("Schedule not found with ID: {}", scheduleId);
            throw new ScheduleNotFoundException("Schedule with ID " + scheduleId + " not found");
        }
        final Medic actor = medicDao.findByEmail(actorUsername)
                .orElseThrow(ForbiddenOperationException::new);
        if (!actor.getId().equals(existingSchedule.getMedicId())) {
            throw new ForbiddenOperationException("The schedule does not belong to the authenticated medic");
        }

        scheduleDao.delete(scheduleId);
        LOGGER.info("Successfully deleted schedule with ID: {}", scheduleId);
    }

    @Transactional
    @Override
    public void deleteScheduleSlot(final UUID scheduleId,
                                   final LocalTime slotStartTime,
                                   final String actorUsername) {
        LOGGER.info("Removing appointment slot starting at {} from schedule {}", slotStartTime, scheduleId);
        if (scheduleId == null) {
            throw new InvalidParameterException("Schedule ID cannot be null");
        }
        if (slotStartTime == null) {
            throw new InvalidParameterException("Slot start time is required");
        }
        if (actorUsername == null || actorUsername.trim().isEmpty()) {
            throw new ForbiddenOperationException();
        }

        final Schedule existingSchedule = scheduleDao.findById(scheduleId)
                .orElseThrow(() -> new ScheduleNotFoundException("Schedule with ID " + scheduleId + " not found"));
        final Medic actor = medicDao.findByEmail(actorUsername)
                .orElseThrow(ForbiddenOperationException::new);
        if (!actor.getId().equals(existingSchedule.getMedicId())) {
            throw new ForbiddenOperationException("The schedule does not belong to the authenticated medic");
        }

        final LocalTime originalStart = existingSchedule.getStartTime();
        final LocalTime originalEnd = existingSchedule.getEndTime();
        if (actor.getAppointmentDuration() == null) {
            throw new InvalidParameterException("Appointment duration is required");
        }
        final Duration appointmentDuration = Duration.between(LocalTime.MIDNIGHT, actor.getAppointmentDuration());
        if (appointmentDuration.isZero() || appointmentDuration.isNegative()) {
            throw new InvalidParameterException("Appointment duration must be positive");
        }

        final Duration offset = Duration.between(originalStart, slotStartTime);
        if (offset.isNegative() || offset.toNanos() % appointmentDuration.toNanos() != 0) {
            throw new InvalidParameterException("Slot start time must match the medic appointment grid");
        }

        LocalTime slotEndTime = slotStartTime.plus(appointmentDuration);
        if (slotEndTime.isAfter(originalEnd)) {
            throw new InvalidParameterException("The appointment slot must be contained in the schedule");
        }

        // A trailing remainder shorter than one appointment can never be booked, so remove it with the last slot.
        if (!slotEndTime.equals(originalEnd)
                && Duration.between(slotEndTime, originalEnd).compareTo(appointmentDuration) < 0) {
            slotEndTime = originalEnd;
        }

        validateReplacementOverlap(existingSchedule, originalStart, slotStartTime);
        validateReplacementOverlap(existingSchedule, slotEndTime, originalEnd);

        scheduleDao.removeInterval(scheduleId, slotStartTime, slotEndTime);
        LOGGER.info("Successfully removed appointment slot {}-{} from schedule {}",
                slotStartTime, slotEndTime, scheduleId);
    }

    private void validateReplacementOverlap(final Schedule existingSchedule,
                                            final LocalTime startTime,
                                            final LocalTime endTime) {
        if (startTime.equals(endTime)) {
            return;
        }
        if (scheduleDao.hasTimeConflict(existingSchedule.getMedicId(), existingSchedule.getWeekday(),
                startTime, endTime, existingSchedule.getId())) {
            throw new ScheduleConflictException("The resulting schedule conflicts with another interval");
        }
    }

    @Transactional
    @Override
    public void updateAllMedicSchedules(UUID medicId, List<Schedule> newSchedules) {
        LOGGER.info("Updating all schedules for medic: {} with {} new schedules", medicId,
                newSchedules != null ? newSchedules.size() : 0);
        if (medicId == null) {
            LOGGER.error("Attempted to update schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        if (newSchedules == null) {
            LOGGER.error("Attempted to update schedules with null schedules list");
            throw new InvalidParameterException("Schedules list cannot be null");
        }

        validateSchedules(medicId, newSchedules);

        LOGGER.info("Deleting existing schedules for medic: {}", medicId);
        scheduleDao.deleteByMedicId(medicId);

        LOGGER.info("Creating {} new schedules for medic: {}", newSchedules.size(), medicId);
        for (Schedule schedule : newSchedules) {
            scheduleDao.create(medicId, schedule.getWeekday(), schedule.getStartTime(), schedule.getEndTime());
            LOGGER.info("Created schedule for medic: {} on {} from {} to {}",
                    medicId, schedule.getWeekday(), schedule.getStartTime(), schedule.getEndTime());
        }
        LOGGER.info("Successfully updated all schedules for medic: {}", medicId);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMedicAvailable(UUID medicId, DayOfWeek weekday, LocalTime time) {
        LOGGER.info("Checking if medic: {} is available on {} at {}", medicId, weekday, time);
        if (medicId == null || weekday == null || time == null) {
            LOGGER.warn("Invalid parameters for availability check - medicId: {}, weekday: {}, time: {}", medicId,
                    weekday, time);
            return false;
        }
        boolean isAvailable = scheduleDao.isMedicAvailableAt(medicId, weekday, time);
        LOGGER.info("Medic: {} availability on {} at {}: {}", medicId, weekday, time, isAvailable);
        return isAvailable;
    }

    @Transactional(readOnly = true)
    @Override
    public void validateSchedules(UUID medicId, List<Schedule> schedules) {
        LOGGER.info("Validating {} schedules for medic: {}", schedules != null ? schedules.size() : 0, medicId);
        if (medicId == null) {
            LOGGER.error("Attempted to validate schedules with null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        if (schedules == null) {
            LOGGER.error("Attempted to validate null schedules list");
            throw new InvalidParameterException("Schedules list cannot be null");
        }

        LOGGER.info("Validating individual schedule parameters and time logic");
        for (Schedule schedule : schedules) {
            validateScheduleParameters(medicId, schedule.getWeekday(), schedule.getStartTime(), schedule.getEndTime());
            validateTimeLogic(schedule.getStartTime(), schedule.getEndTime());
        }

        LOGGER.info("Checking for conflicts between {} schedules", schedules.size());
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                Schedule schedule1 = schedules.get(i);
                Schedule schedule2 = schedules.get(j);

                if (schedule1.getWeekday() == schedule2.getWeekday()) {
                    if (timesOverlap(schedule1.getStartTime(), schedule1.getEndTime(),
                            schedule2.getStartTime(), schedule2.getEndTime())) {
                        LOGGER.error("Schedule conflict detected on {} between {}-{} and {}-{}",
                                schedule1.getWeekday(), schedule1.getStartTime(), schedule1.getEndTime(),
                                schedule2.getStartTime(), schedule2.getEndTime());
                        throw new ScheduleConflictException("Conflicting schedules for " + schedule1.getWeekday());
                    }
                }
            }
        }
        LOGGER.info("Successfully validated all {} schedules for medic: {}", schedules.size(), medicId);
    }

    private void validateScheduleParameters(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        if (medicId == null) {
            LOGGER.error("Schedule validation failed: null medic ID");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        if (weekday == null) {
            LOGGER.error("Schedule validation failed: null weekday for medic: {}", medicId);
            throw new InvalidParameterException("Weekday cannot be null");
        }

        if (startTime == null) {
            LOGGER.error("Schedule validation failed: null start time for medic: {} on {}", medicId, weekday);
            throw new InvalidParameterException("Start time cannot be null");
        }

        if (endTime == null) {
            LOGGER.error("Schedule validation failed: null end time for medic: {} on {}", medicId, weekday);
            throw new InvalidParameterException("End time cannot be null");
        }
    }

    private void validateTimeLogic(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            LOGGER.error("Invalid time logic: start time {} must be before end time {}", startTime, endTime);
            throw new InvalidParameterException("Start time must be before end time");
        }
        if (startTime.isBefore(LocalTime.of(6, 0)) || endTime.isAfter(LocalTime.of(22, 0))) {
            throw new InvalidParameterException("Schedule must be between 06:00 and 22:00");
        }
        final Duration duration = Duration.between(startTime, endTime);
        if (duration.compareTo(MINIMUM_SCHEDULE_DURATION) < 0) {
            throw new InvalidParameterException("Schedule duration must be at least 30 minutes");
        }
        if (duration.compareTo(Duration.ofHours(12)) > 0) {
            throw new InvalidParameterException("Schedule duration cannot exceed 12 hours");
        }
    }

    private boolean timesOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasScheduleOverlaps(UUID medicId, List<DayOfWeek> weekdays, LocalTime startTime, LocalTime endTime) {
        if (medicId == null) {
            LOGGER.error("Medic ID cannot be null for overlap validation");
            throw new InvalidParameterException("Medic ID cannot be null");
        }

        if (weekdays == null || weekdays.isEmpty()) {
            LOGGER.debug("No weekdays provided for overlap validation - medicId: {}", medicId);
            return false;
        }

        if (startTime == null || endTime == null) {
            LOGGER.error("Start time and end time cannot be null for overlap validation - medicId: {}", medicId);
            throw new InvalidParameterException("Start time and end time cannot be null");
        }

        LOGGER.debug("Checking schedule overlaps for medic {} with {} weekdays", medicId, weekdays.size());

        List<Schedule> existingSchedules = scheduleDao.findByMedicId(medicId);

        for (DayOfWeek day : weekdays) {
            for (Schedule existingSchedule : existingSchedules) {
                if (existingSchedule.getWeekday() == day) {
                    if (timesOverlap(startTime, endTime, existingSchedule.getStartTime(),
                            existingSchedule.getEndTime())) {
                        LOGGER.debug("Schedule overlap detected for medic {} on day {} - new: {}-{}, existing: {}-{}",
                                medicId, day, startTime, endTime, existingSchedule.getStartTime(),
                                existingSchedule.getEndTime());
                        return true;
                    }
                }
            }
        }

        LOGGER.debug("No schedule overlaps found for medic {} with {} weekdays", medicId, weekdays.size());
        return false;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canMedicAccessByUsername(String username, UUID scheduleId) {
        LOGGER.debug("Checking if medic with username '{}' can access schedule: {}", username, scheduleId);

        if (username == null || scheduleId == null) {
            LOGGER.warn("Username or scheduleId is null - denying access");
            return false;
        }

        Optional<Schedule> schedule = scheduleDao.findById(scheduleId);
        if (!schedule.isPresent()) {
            LOGGER.warn("Schedule not found: {} - denying access", scheduleId);
            return false;
        }

        boolean canAccess = scheduleDao.canMedicAccessScheduleByUsername(username, scheduleId);

        LOGGER.debug("Access check result for medic '{}' accessing schedule {}: {}", username, scheduleId, canAccess);
        return canAccess;
    }
}
