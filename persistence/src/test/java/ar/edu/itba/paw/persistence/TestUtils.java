package ar.edu.itba.paw.persistence;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.persistence.EntityManager;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;

public final class TestUtils {

    private TestUtils() {
    }

    public static long countStatements(EntityManager em, Supplier<?> action) {
        final Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        em.flush();
        em.clear();
        statistics.clear();
        action.get();
        return statistics.getPrepareStatementCount();
    }

    public static int rowCount(JdbcTemplate jdbcTemplate, String table) {
        return rowCount(jdbcTemplate, table, null);
    }

    public static int rowCount(JdbcTemplate jdbcTemplate, String table, String whereClause, Object... arguments) {
        if (!table.matches("[a-z_]+")) {
            throw new IllegalArgumentException("Unsafe test table name: " + table);
        }

        final String sql = "SELECT COUNT(*) FROM " + table
                + (whereClause == null || whereClause.trim().isEmpty() ? "" : " WHERE " + whereClause);
        final Integer count = jdbcTemplate.queryForObject(sql, Integer.class, arguments);
        if (count == null) {
            throw new AssertionError("COUNT(*) returned null for table " + table);
        }
        return count;
    }

    public static void assertRowCount(JdbcTemplate jdbcTemplate, int expected, String table) {
        assertEquals(expected, rowCount(jdbcTemplate, table));
    }

    public static void assertRowCount(JdbcTemplate jdbcTemplate, int expected, String table,
                                      String whereClause, Object... arguments) {
        assertEquals(expected, rowCount(jdbcTemplate, table, whereClause, arguments));
    }

    public static UUID insertTestSchedule(JdbcTemplate jdbcTemplate, UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String scheduleId = UUID.randomUUID().toString();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO schedules (" +
                            " id, medic_id, weekday, start_time, end_time, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, scheduleId);
            ps.setString(2, medicId.toString());
            ps.setString(3, weekday.name());
            ps.setTime(4, java.sql.Time.valueOf(startTime));
            ps.setTime(5, java.sql.Time.valueOf(endTime));
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });

        return UUID.fromString(scheduleId);
    }

    public static void insertTestPasswordResetToken(JdbcTemplate jdbcTemplate, UUID userId, String token, LocalDateTime expiresAt, LocalDateTime usedAt) {
        String tokenSql = "INSERT INTO password_reset_tokens (token, user_id, expires_at, used_at) VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(tokenSql);
            ps.setString(1, token);
            ps.setString(2, userId.toString());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(expiresAt));
            if (usedAt != null) {
                ps.setTimestamp(4, java.sql.Timestamp.valueOf(usedAt));
            } else {
                ps.setNull(4, java.sql.Types.TIMESTAMP);
            }
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static UUID insertTestFolder(JdbcTemplate jdbcTemplate) {
        UUID folderId = UUID.randomUUID();
        String folderSql = "INSERT INTO folders (id) VALUES (?)";

        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(folderSql);
            ps.setString(1, folderId.toString());
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return folderId;
    }

    public static UUID insertTestFile(JdbcTemplate jdbcTemplate, UUID folderId, String filename, byte[] content) {
        UUID fileId = UUID.randomUUID();
        String fileSql = "INSERT INTO folder_files (id, folder_id, filename, file) VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(fileSql);
            ps.setString(1, fileId.toString());
            ps.setString(2, folderId.toString());
            ps.setString(3, filename);
            ps.setBytes(4, content);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return fileId;
    }

    public static UUID insertTestAppointment(JdbcTemplate jdbcTemplate, UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        UUID appointmentId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason) VALUES (?, ?, ?, ?, ?)",
                appointmentId, medicId, patientId, Timestamp.valueOf(appointmentAt), reason);
        return appointmentId;
    }

}
