package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.model.Schedule;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ScheduleJpaDao implements ScheduleDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Schedule> findById(UUID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(em.find(Schedule.class, id));
    }

    @Override
    public List<Schedule> findByMedicId(UUID medicId) {
        if (medicId == null) {
            return List.of();
        }
        
        TypedQuery<Schedule> query = em.createQuery(
            "SELECT s FROM Schedule s WHERE s.medicId = :medicId ORDER BY s.weekday, s.startTime", 
            Schedule.class);
        query.setParameter("medicId", medicId);
        return query.getResultList();
    }

    @Override
    public List<Schedule> findByMedicIdAndWeekday(UUID medicId, DayOfWeek weekday) {
        if (medicId == null || weekday == null) {
            return List.of();
        }
        
        TypedQuery<Schedule> query = em.createQuery(
            "SELECT s FROM Schedule s WHERE s.medicId = :medicId AND s.weekday = :weekday ORDER BY s.startTime", 
            Schedule.class);
        query.setParameter("medicId", medicId);
        query.setParameter("weekday", weekday);
        return query.getResultList();
    }

    @Override
    public Schedule create(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        if (medicId == null || weekday == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("All parameters are required for creating a schedule");
        }
        
        Schedule schedule = new Schedule(medicId, weekday, startTime, endTime);
        em.persist(schedule);
        return schedule;
    }

    @Override
    public Schedule update(UUID id, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        if (id == null) {
            throw new IllegalArgumentException("Schedule ID cannot be null");
        }
        Schedule schedule = em.find(Schedule.class, id);
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule not found with ID: " + id);
        }
        schedule.setWeekday(weekday);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        return em.merge(schedule);
    }

    @Override
    public void delete(UUID id) {
        if (id == null) {
            return;
        }
        Schedule schedule = em.find(Schedule.class, id);
        if (schedule != null) {
            em.remove(schedule);
        }
    }

    @Override
    public void removeInterval(final UUID id, final LocalTime startTime, final LocalTime endTime) {
        if (id == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Schedule ID and interval are required");
        }

        final Schedule schedule = em.find(Schedule.class, id);
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule not found with ID: " + id);
        }

        final LocalTime originalStart = schedule.getStartTime();
        final LocalTime originalEnd = schedule.getEndTime();

        if (startTime.equals(originalStart) && endTime.equals(originalEnd)) {
            em.remove(schedule);
            return;
        }

        if (startTime.equals(originalStart)) {
            schedule.setStartTime(endTime);
            return;
        }

        if (endTime.equals(originalEnd)) {
            schedule.setEndTime(startTime);
            return;
        }

        schedule.setEndTime(startTime);
        em.persist(new Schedule(schedule.getMedicId(), schedule.getWeekday(), endTime, originalEnd));
    }

    @Override
    public void deleteByMedicId(UUID medicId) {
        if (medicId == null) {
            return;
        }
        
        em.createQuery("DELETE FROM Schedule s WHERE s.medicId = :medicId")
          .setParameter("medicId", medicId)
          .executeUpdate();
    }

    @Override
    public boolean hasTimeConflict(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime, UUID excludeScheduleId) {
        if (medicId == null || weekday == null || startTime == null || endTime == null) {
            return false;
        }
        
        StringBuilder jpql = new StringBuilder(
            "SELECT COUNT(s) FROM Schedule s WHERE s.medicId = :medicId AND s.weekday = :weekday AND " +
            "((s.startTime < :endTime AND s.endTime > :startTime))");
        
        if (excludeScheduleId != null) {
            jpql.append(" AND s.id != :excludeScheduleId");
        }
        
        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
        query.setParameter("medicId", medicId);
        query.setParameter("weekday", weekday);
        query.setParameter("startTime", startTime);
        query.setParameter("endTime", endTime);
        
        if (excludeScheduleId != null) {
            query.setParameter("excludeScheduleId", excludeScheduleId);
        }
        
        return query.getSingleResult() > 0;
    }

    @Override
    public boolean isMedicAvailableAt(UUID medicId, DayOfWeek weekday, LocalTime time) {
        if (medicId == null || weekday == null || time == null) {
            return false;
        }
        
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(s) FROM Schedule s WHERE s.medicId = :medicId AND s.weekday = :weekday AND " +
            "s.startTime <= :time AND s.endTime > :time", 
            Long.class);
        query.setParameter("medicId", medicId);
        query.setParameter("weekday", weekday);
        query.setParameter("time", time);
        
        return query.getSingleResult() > 0;
    }
    
    @Override
    public boolean canMedicAccessScheduleByUsername(String username, UUID scheduleId) {
        if (username == null || scheduleId == null) {
            return false;
        }
        
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(s) FROM Schedule s " +
            "JOIN Medic m ON s.medicId = m.id " +
            "JOIN User u ON m.user.id = u.id " +
            "WHERE s.id = :scheduleId AND u.email = :username", 
            Long.class);
        query.setParameter("scheduleId", scheduleId);
        query.setParameter("username", username);
        
        return query.getSingleResult() > 0;
    }
}
