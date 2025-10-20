package ar.edu.itba.paw.persistence;

import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public final class TestUtils {

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    private static final String  PATIENT_ID_NUMBER = "DNI2345678";
    private static final String  PATIENT_FIRST     = "Marie";
    private static final String  PATIENT_LAST      = "Curie";
    private static final String  PATIENT_EMAIL     = "marie@example.com";
    private static final String  PATIENT_MOBILE    = "+54-11-5555-0001";
    private static final String COVERAGE_NAME = "HealthPlus";
    private static final String  COVERAGE_PLAN     = "Plan 210";
    private static final String AFFILIATE_NUMBER = "AFF123456";

    // Medic test data
    private static final String  MEDIC_ID_NUMBER = "DNI3456789";
    private static final String  MEDIC_FIRST     = "Albert";
    private static final String  MEDIC_LAST      = "Einstein";
    private static final String  MEDIC_EMAIL     = "albert@example.com";
    private static final String  MEDIC_MOBILE    = "+54-11-5555-0002";
    private static final String  LICENSE_NUMBER  = "MED123456";
    private static final String  SPECIALTY       = "Cardiology";
    private static final String APPOINTMENT_REASON = "Regular checkup";

    private TestUtils() {
    }

    public static void insertTestUser(JdbcTemplate jdbcTemplate) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());

        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    " INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, ID_NUMBER);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, EMAIL);
            ps.setString(7, MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });
    }

    public static void insertTestPatient(JdbcTemplate jdbcTemplate){
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        String patientUserId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    " INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientUserId);
            ps.setString(2, PATIENT_ID_NUMBER);
            ps.setString(3, PATIENT_FIRST);
            ps.setString(4, PATIENT_LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, PATIENT_EMAIL);
            ps.setString(7, PATIENT_MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, patientUserId);
            ps.setString(3, COVERAGE_NAME);
            ps.setString(4, COVERAGE_PLAN);
            ps.setString(5, AFFILIATE_NUMBER);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
    }

    public static void insertTestMedic(JdbcTemplate jdbcTemplate){
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        String medicUserId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    " INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, medicUserId);
            ps.setString(2, MEDIC_ID_NUMBER);
            ps.setString(3, MEDIC_FIRST);
            ps.setString(4, MEDIC_LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, MEDIC_EMAIL);
            ps.setString(7, MEDIC_MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO medics (" +
                            " id, user_id, license_number, specialty, appointment_duration, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, medicUserId);
            ps.setString(3, LICENSE_NUMBER);
            ps.setString(4, SPECIALTY);
            ps.setTime(5, java.sql.Time.valueOf("00:30:00")); // 30 minutes default
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
    }

    public static UUID insertTestUser(JdbcTemplate jdbcTemplate, String idNumber, String firstName, String lastName, String email, String mobile) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        UUID userId = java.util.UUID.randomUUID();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    " INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId.toString());
            ps.setString(2, idNumber);
            ps.setString(3, firstName);
            ps.setString(4, lastName);
            ps.setDate(5, dobSql);
            ps.setString(6, email);
            ps.setString(7, mobile);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });

        return userId;
    }

    public static UUID insertTestPatient(JdbcTemplate jdbcTemplate, UUID userId, String affiliateNumber, String coverageName, String coveragePlan) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        UUID patientId = java.util.UUID.randomUUID();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientId.toString());
            ps.setString(2, userId.toString());
            ps.setString(3, coverageName);
            ps.setString(4, coveragePlan);
            ps.setString(5, affiliateNumber);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });

        return patientId;
    }

    public static UUID insertTestMedic(JdbcTemplate jdbcTemplate, UUID userId, String licenseNumber, String specialty) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        UUID medicId = UUID.randomUUID();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO medics (" +
                            " id, user_id, license_number, specialty, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, medicId.toString());
            ps.setString(2, userId.toString());
            ps.setString(3, licenseNumber);
            ps.setString(4, specialty);
            ps.setTimestamp(5, now);
            ps.setTimestamp(6, now);
            return ps;
        });

        return medicId;
    }

    public static UUID insertTestUserAndMedic(JdbcTemplate jdbcTemplate) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        String userId = UUID.randomUUID().toString();
        String medicId = UUID.randomUUID().toString();

        // Insert user
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId);
            ps.setString(2, ID_NUMBER);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, EMAIL);
            ps.setString(7, MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });

        // Insert medic
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO medics (" +
                            " id, user_id, license_number, specialty, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, medicId);
            ps.setString(2, userId);
            ps.setString(3, LICENSE_NUMBER);
            ps.setString(4, SPECIALTY);
            ps.setTimestamp(5, now);
            ps.setTimestamp(6, now);
            return ps;
        });

        return UUID.fromString(medicId);
    }

    public static String insertTestUserAndPatient(JdbcTemplate jdbcTemplate) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        // First insert the user
        String userId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                                    " id, id_number, first_name, last_name, date_of_birth," +
                                    " email, mobile, password_hash, created_at, updated_at, locale" +
                                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId);
            ps.setString(2, ID_NUMBER);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, EMAIL);
            ps.setString(7, MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });

        // Then insert the patient
        String patientId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientId);
            ps.setString(2, userId);
            ps.setString(3, COVERAGE_NAME);
            ps.setString(4, COVERAGE_PLAN);
            ps.setString(5, AFFILIATE_NUMBER);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });

        return patientId;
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

    public static UUID insertTestAppointment(JdbcTemplate jdbcTemplate, UUID medicId, UUID patientId, LocalDateTime appointmentAt) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String appointmentId = UUID.randomUUID().toString();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO appointments (" +
                            " id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, appointmentId);
            ps.setString(2, medicId.toString());
            ps.setString(3, patientId.toString());
            ps.setTimestamp(4, Timestamp.valueOf(appointmentAt));
            ps.setString(5, APPOINTMENT_REASON);
            ps.setTime(6, java.sql.Time.valueOf(LocalTime.of(0, 30))); // 30 min duration
            ps.setTimestamp(7, now);
            ps.setTimestamp(8, now);
            return ps;
        });

        return UUID.fromString(appointmentId);
    }


    public static UUID insertTestExam(JdbcTemplate jdbcTemplate, UUID appointmentId, UUID patientId, UUID medicId, String description, String type, UUID orderFolderId, UUID resultFolderId) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String examId = UUID.randomUUID().toString();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO exams (" +
                            " id, appointment_id, patient_id, medic_id, description, type, order_folder_id, result_folder_id, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, examId);
            ps.setString(2, appointmentId != null ? appointmentId.toString() : null);
            ps.setString(3, patientId.toString());
            ps.setString(4, medicId.toString());
            ps.setString(5, description);
            ps.setString(6, type);
            ps.setString(7, orderFolderId != null ? orderFolderId.toString() : null);
            ps.setString(8, resultFolderId != null ? resultFolderId.toString() : null);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });

        return UUID.fromString(examId);
    }

    public static UUID insertTestAppointment(JdbcTemplate jdbcTemplate, UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        UUID appointmentId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason) VALUES (?, ?, ?, ?, ?)",
                appointmentId, medicId, patientId, Timestamp.valueOf(appointmentAt), reason);
        return appointmentId;
    }

}
