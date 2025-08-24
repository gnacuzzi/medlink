package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.interfaces.MedicOfficeService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.MedicOffice;
import ar.edu.itba.paw.model.dto.ScheduleRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleDao scheduleDao;
    private final MedicOfficeService medicOfficeService;

    @Autowired
    public ScheduleServiceImpl(final ScheduleDao scheduleDao, final MedicOfficeService medicOfficeService) {
        this.scheduleDao = scheduleDao;
        this.medicOfficeService = medicOfficeService;
    }

    @Override
    public Schedule findById(UUID id) {
        ScheduleRow row = scheduleDao.findById(id);
        if (row == null)
            return null;
        return buildScheduleFromRow(row);
    }

    @Override
    public List<Schedule> findByMedicOfficeId(UUID medicOfficeId) {
        List<ScheduleRow> rows = scheduleDao.findByMedicOfficeId(medicOfficeId);
        return rows.stream()
                .map(this::buildScheduleFromRow)
                .toList();
    }

    @Override
    public List<Schedule> findByWeekday(DayOfWeek weekday) {
        List<ScheduleRow> rows = scheduleDao.findByWeekday(weekday);
        return rows.stream()
                .map(this::buildScheduleFromRow)
                .toList();
    }

    @Override
    public List<Schedule> findByMedicOfficeIdAndWeekday(UUID medicOfficeId, DayOfWeek weekday) {
        List<ScheduleRow> rows = scheduleDao.findByMedicOfficeIdAndWeekday(medicOfficeId, weekday);
        return rows.stream()
                .map(this::buildScheduleFromRow)
                .toList();
    }

    @Override
    public List<Schedule> findAll() {
        List<ScheduleRow> rows = scheduleDao.findAll();
        return rows.stream()
                .map(this::buildScheduleFromRow)
                .toList();
    }

    @Override
    public Schedule create(UUID medicOfficeId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        ScheduleRow row = scheduleDao.create(medicOfficeId, weekday, startTime, endTime);
        return buildScheduleFromRow(row);
    }

    @Override
    public Schedule update(Schedule schedule) {
        // Convert Schedule to ScheduleRow for update
        ScheduleRow row = new ScheduleRow();
        row.setId(schedule.getId());
        row.setMedicOfficeId(schedule.getMedicOffice().getId());
        row.setWeekday(schedule.getWeekday());
        row.setStartTime(schedule.getStartTime());
        row.setEndTime(schedule.getEndTime());
        row.setCreatedAt(schedule.getCreatedAt());
        row.setUpdatedAt(schedule.getUpdatedAt());

        ScheduleRow updatedRow = scheduleDao.update(row);
        return buildScheduleFromRow(updatedRow);
    }

    @Override
    public void delete(UUID id) {
        scheduleDao.delete(id);
    }

    private Schedule buildScheduleFromRow(ScheduleRow row) {
        MedicOffice medicOffice = medicOfficeService.findById(row.getMedicOfficeId());
        if (medicOffice == null) {
            throw new IllegalStateException("MedicOffice not found for schedule: " + row.getId());
        }

        Schedule schedule = new Schedule(medicOffice, row.getWeekday(), row.getStartTime(), row.getEndTime());
        schedule.setId(row.getId());
        schedule.setCreatedAt(row.getCreatedAt());
        schedule.setUpdatedAt(row.getUpdatedAt());
        return schedule;
    }
}
