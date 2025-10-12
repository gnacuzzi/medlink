package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;

//@Repository
public class ExamJdbcDao implements ExamDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final String FILE_PATIENT_OWNERSHIP_QUERY = "SELECT EXISTS(" +
            " SELECT 1" +
            " FROM folder_files f" +
            " JOIN exams e ON e.order_folder_id = f.folder_id OR e.result_folder_id = f.folder_id" +
            " JOIN patients p ON e.patient_id = p.id" +
            " JOIN users u ON p.user_id = u.id" +
            " WHERE f.id = ? AND LOWER(u.email) = LOWER(?)" +
            ")";

    private static final String FILE_MEDIC_OWNERSHIP_QUERY = "SELECT EXISTS(" +
            " SELECT 1" +
            " FROM folder_files f" +
            " JOIN exams e ON e.order_folder_id = f.folder_id OR e.result_folder_id = f.folder_id" +
            " JOIN medics m ON e.medic_id = m.id" +
            " JOIN users u ON m.user_id = u.id" +
            " WHERE f.id = ? AND LOWER(u.email) = LOWER(?)" +
            ")";

    // Base SELECT query to fetch exam with all related entities
    private static final String SELECT_QUERY = "SELECT " +
    // Exam fields
            "e.id as exam_id, e.appointment_id, e.patient_id, e.medic_id, " +
            "e.description, e.type, e.order_folder_id, e.result_folder_id, e.result_response, " +
            "e.created_at as exam_created_at, e.updated_at as exam_updated_at, " +

            // Patient fields
            "p.id as patient_id, p.user_id as patient_user_id, p.coverage_name, p.coverage_plan, p.affiliate_number, " +
            "p.created_at as patient_created_at, p.updated_at as patient_updated_at, " +

            // Patient User fields
            "pu.id as patient_user_id, pu.id_number as patient_id_number, pu.first_name as patient_first_name, " +
            "pu.last_name as patient_last_name, pu.date_of_birth as patient_date_of_birth, " +
            "pu.email as patient_email, pu.mobile as patient_mobile, pu.password_hash as patient_password_hash, " +
            "pu.locale as patient_locale, pu.created_at as patient_user_created_at, pu.updated_at as patient_user_updated_at, " +

            // Medic fields
            "m.id as medic_id, m.user_id as medic_user_id, m.license_number, m.specialty, " +
            "m.created_at as medic_created_at, m.updated_at as medic_updated_at, " +

            // Medic User fields
            "mu.id as medic_user_id, mu.id_number as medic_id_number, mu.first_name as medic_first_name, " +
            "mu.last_name as medic_last_name, mu.date_of_birth as medic_date_of_birth, " +
            "mu.email as medic_email, mu.mobile as medic_mobile, mu.password_hash as medic_password_hash, " +
            "mu.locale as medic_locale, mu.created_at as medic_user_created_at, mu.updated_at as medic_user_updated_at, " +

            // Appointment fields
            "a.id as appointment_id, a.appointment_at, a.reason, a.duration, " +
            "a.created_at as appointment_created_at, a.updated_at as appointment_updated_at " +

            "FROM exams e " +
            "INNER JOIN patients p ON e.patient_id = p.id " +
            "INNER JOIN users pu ON p.user_id = pu.id " +
            "INNER JOIN medics m ON e.medic_id = m.id " +
            "INNER JOIN users mu ON m.user_id = mu.id " +
            "LEFT JOIN appointments a ON e.appointment_id = a.id";

    private final RowMapper<Exam> ROW_MAPPER = (rs, rowNum) -> {
        Exam exam = new Exam();

        // Map Exam basic fields
        exam.setId(UUID.fromString(rs.getString("exam_id")));
        exam.setDescription(rs.getString("description"));
        exam.setType(rs.getString("type"));
        exam.setResultResponse(rs.getString("result_response"));

        // Cargar solo metadata de archivos (filename), NO el bytearray para mejor
        // performance
        String orderFolderIdStr = rs.getString("order_folder_id");
        if (orderFolderIdStr != null) {
            List<File> orderFiles = loadFileMetadataFromFolder(UUID.fromString(orderFolderIdStr));
            exam.setOrderFiles(orderFiles);
        }

        String resultFolderIdStr = rs.getString("result_folder_id");
        if (resultFolderIdStr != null) {
            List<File> resultFiles = loadFileMetadataFromFolder(UUID.fromString(resultFolderIdStr));
            exam.setResultFiles(resultFiles);
        }

        exam.setCreatedAt(rs.getTimestamp("exam_created_at").toLocalDateTime());
        exam.setUpdatedAt(rs.getTimestamp("exam_updated_at").toLocalDateTime());

        // Map Patient with User
        Patient patient = new Patient();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        patient.setCoverageName(rs.getString("coverage_name"));
        patient.setCoveragePlan(rs.getString("coverage_plan"));
        patient.setAffiliateNumber(rs.getString("affiliate_number"));
        patient.setCreatedAt(rs.getTimestamp("patient_created_at").toLocalDateTime());
        patient.setUpdatedAt(rs.getTimestamp("patient_updated_at").toLocalDateTime());

        // Map Patient User
        User patientUser = new User();
        patientUser.setId(UUID.fromString(rs.getString("patient_user_id")));
        patientUser.setIdNumber(rs.getString("patient_id_number"));
        patientUser.setFirstName(rs.getString("patient_first_name"));
        patientUser.setLastName(rs.getString("patient_last_name"));
        if (rs.getDate("patient_date_of_birth") != null) {
            patientUser.setDateOfBirth(rs.getDate("patient_date_of_birth").toLocalDate());
        }
        patientUser.setEmail(rs.getString("patient_email"));
        patientUser.setMobile(rs.getString("patient_mobile"));
        patientUser.setPasswordHash(rs.getString("patient_password_hash"));
        patientUser.setLocale(rs.getString("patient_locale"));
        patientUser.setCreatedAt(rs.getTimestamp("patient_user_created_at").toLocalDateTime());
        patientUser.setUpdatedAt(rs.getTimestamp("patient_user_updated_at").toLocalDateTime());
        patient.setUser(patientUser);
        exam.setPatient(patient);

        // Map Medic with User
        Medic medic = new Medic();
        medic.setId(UUID.fromString(rs.getString("medic_id")));
        medic.setLicenseNumber(rs.getString("license_number"));
        medic.setSpecialty(rs.getString("specialty"));
        medic.setCreatedAt(rs.getTimestamp("medic_created_at").toLocalDateTime());
        medic.setUpdatedAt(rs.getTimestamp("medic_updated_at").toLocalDateTime());

        // Map Medic User
        User medicUser = new User();
        medicUser.setId(UUID.fromString(rs.getString("medic_user_id")));
        medicUser.setIdNumber(rs.getString("medic_id_number"));
        medicUser.setFirstName(rs.getString("medic_first_name"));
        medicUser.setLastName(rs.getString("medic_last_name"));
        if (rs.getDate("medic_date_of_birth") != null) {
            medicUser.setDateOfBirth(rs.getDate("medic_date_of_birth").toLocalDate());
        }
        medicUser.setEmail(rs.getString("medic_email"));
        medicUser.setMobile(rs.getString("medic_mobile"));
        medicUser.setPasswordHash(rs.getString("medic_password_hash"));
        medicUser.setLocale(rs.getString("medic_locale"));
        medicUser.setCreatedAt(rs.getTimestamp("medic_user_created_at").toLocalDateTime());
        medicUser.setUpdatedAt(rs.getTimestamp("medic_user_updated_at").toLocalDateTime());
        medic.setUser(medicUser);
        exam.setMedic(medic);

        // Map Appointment (only if exists)
        String appointmentIdStr = rs.getString("appointment_id");
        if (appointmentIdStr != null) {
            Appointment appointment = new Appointment();
            appointment.setId(UUID.fromString(appointmentIdStr));
            appointment.setAppointmentAt(rs.getTimestamp("appointment_at").toLocalDateTime());
            appointment.setReason(rs.getString("reason"));
            appointment.setDuration(rs.getTime("duration") != null ? rs.getTime("duration").toLocalTime() : null);
            appointment.setCreatedAt(rs.getTimestamp("appointment_created_at").toLocalDateTime());
            appointment.setUpdatedAt(rs.getTimestamp("appointment_updated_at").toLocalDateTime());
            appointment.setMedic(medic);
            appointment.setPatient(patient);
            exam.setAppointment(appointment);
        } else {
            exam.setAppointment(null);
        }

        return exam;
    };

    //@Autowired
    public ExamJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("exams")
                .usingColumns("id", "appointment_id", "patient_id", "medic_id", "description", "type",
                        "order_folder_id", "result_folder_id");
    }

    @Override
    public Exam findById(final UUID id) {
        final List<Exam> list = jdbcTemplate.query(
                SELECT_QUERY + " WHERE e.id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Exam> findAll(final UUID appointmentId, final UUID patientId, final String type) {
        StringBuilder query = new StringBuilder(SELECT_QUERY);
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        boolean hasWhere = false;

        if (appointmentId != null) {
            query.append(" WHERE e.appointment_id = ?");
            params.add(appointmentId);
            types.add(Types.OTHER);
            hasWhere = true;
        }

        if (patientId != null) {
            query.append(hasWhere ? " AND" : " WHERE").append(" e.patient_id = ?");
            params.add(patientId);
            types.add(Types.OTHER);
            hasWhere = true;
        }

        if (type != null && !type.trim().isEmpty()) {
            query.append(hasWhere ? " AND" : " WHERE").append(" e.type = ?");
            params.add(type.trim());
            types.add(Types.VARCHAR);
        }

        query.append(" ORDER BY e.created_at DESC");

        return jdbcTemplate.query(query.toString(), params.toArray(), types.stream().mapToInt(i -> i).toArray(),
                ROW_MAPPER);
    }

    @Override
    public PaginatedResult<Exam> findAllPaginated(final UUID appointmentId, final UUID patientId,
            final String type, int page, int pageSize, final UUID medicId) {

        StringBuilder baseQueryBuilder = new StringBuilder(SELECT_QUERY);
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        boolean hasWhere = addFiltersToQuery(baseQueryBuilder, params, types, appointmentId, patientId, type, medicId);

        String countQuery = "SELECT COUNT(*) FROM exams e " +
                "INNER JOIN patients p ON e.patient_id = p.id " +
                "INNER JOIN users pu ON p.user_id = pu.id " +
                "INNER JOIN medics m ON e.medic_id = m.id " +
                "INNER JOIN users mu ON m.user_id = mu.id " +
                "LEFT JOIN appointments a ON e.appointment_id = a.id";

        if (hasWhere) {
            String whereClause = baseQueryBuilder.toString().substring(baseQueryBuilder.toString().indexOf(" WHERE"));
            countQuery += whereClause;
        }

        Integer totalItemsResult = jdbcTemplate.queryForObject(countQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;

        String paginatedQuery = baseQueryBuilder.toString() +
                " ORDER BY e.created_at DESC LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Exam> exams = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);

        return new PaginatedResult<>(exams, totalItems, pageSize, page, totalPages);
    }

    private boolean addFiltersToQuery(StringBuilder queryBuilder, List<Object> params, List<Integer> types,
            UUID appointmentId, UUID patientId, String type, UUID medicId) {
        boolean hasWhere = false;

        if (appointmentId != null) {
            queryBuilder.append(" WHERE e.appointment_id = ?");
            params.add(appointmentId);
            types.add(Types.OTHER);
            hasWhere = true;
        }

        if (patientId != null) {
            queryBuilder.append(hasWhere ? " AND" : " WHERE").append(" e.patient_id = ?");
            params.add(patientId);
            types.add(Types.OTHER);
            hasWhere = true;
        }

        if (medicId != null) {
            queryBuilder.append(hasWhere ? " AND" : " WHERE").append(" e.medic_id = ?");
            params.add(medicId);
            types.add(Types.OTHER);
            hasWhere = true;
        }

        if (type != null && !type.trim().isEmpty()) {
            queryBuilder.append(hasWhere ? " AND" : " WHERE").append(" e.type = ?");
            params.add(type.trim());
            types.add(Types.VARCHAR);
        }

        return hasWhere;
    }

    @Override
    public Exam create(Exam exam, UUID orderFolderId, UUID resultFolderId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("appointment_id", exam.getAppointment() != null ? exam.getAppointment().getId() : null);
        args.put("patient_id", exam.getPatient() != null ? exam.getPatient().getId() : null);
        args.put("medic_id", exam.getMedic() != null ? exam.getMedic().getId() : null);
        args.put("description", exam.getDescription());
        args.put("type", exam.getType());
        args.put("order_folder_id", orderFolderId);
        args.put("result_folder_id", resultFolderId);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        return findById(id);
    }

    @Override
    public Exam update(final UUID id, final Exam exam) {
        jdbcTemplate.update(
                "UPDATE exams SET description = ?, type = ?, result_response = ? WHERE id = ?",
                exam.getDescription(),
                exam.getType(),
                exam.getResultResponse(),
                id);

        return findById(id);
    }

    @Override
    public UUID getResultsFolderId(final UUID examId) {
        return jdbcTemplate.queryForObject("SELECT result_folder_id FROM exams WHERE id = ?", UUID.class, examId);
    }

    @Override
    public boolean isFileOwnedByPatientUsername(UUID fileId, String username) {
        if (fileId == null || username == null) {
            return false;
        }
        Boolean owned = jdbcTemplate.queryForObject(FILE_PATIENT_OWNERSHIP_QUERY, Boolean.class, fileId, username);
        return Boolean.TRUE.equals(owned);
    }

    @Override
    public boolean isFileOwnedByMedicUsername(UUID fileId, String username) {
        if (fileId == null || username == null) {
            return false;
        }
        Boolean owned = jdbcTemplate.queryForObject(FILE_MEDIC_OWNERSHIP_QUERY, Boolean.class, fileId, username);
        return Boolean.TRUE.equals(owned);
    }

    @Override
    public long countPendingExamsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }
        String query = "SELECT COUNT(*) FROM exams e " +
                      "WHERE e.medic_id = ? AND (" +
                      "e.result_folder_id IS NULL OR " +
                      "NOT EXISTS (SELECT 1 FROM folder_files ff WHERE ff.folder_id = e.result_folder_id)" +
                      ")";
        Long count = jdbcTemplate.queryForObject(query, Long.class, medicId);
        return count != null ? count : 0;
    }

    @Override
    public long countPendingExamsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }
        String query = "SELECT COUNT(*) FROM exams e " +
                      "WHERE e.patient_id = ? AND (" +
                      "e.result_folder_id IS NULL OR " +
                      "NOT EXISTS (SELECT 1 FROM folder_files ff WHERE ff.folder_id = e.result_folder_id)" +
                      ")";
        Long count = jdbcTemplate.queryForObject(query, Long.class, patientId);
        return count != null ? count : 0;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM exams WHERE id = ?", id);
    }

    // Método optimizado: carga solo metadata (SIN bytes) - súper rápido
    private List<File> loadFileMetadataFromFolder(UUID folderId) {
        return jdbcTemplate.query(
                "SELECT id, folder_id, filename, created_at, updated_at FROM folder_files WHERE folder_id = ? ORDER BY created_at DESC",
                (rs, rowNum) -> {
                    File file = new File();
                    file.setId(UUID.fromString(rs.getString("id")));
                    file.setFolderId(UUID.fromString(rs.getString("folder_id")));
                    file.setFilename(rs.getString("filename"));
                    // NO cargar file.setFile() - bytes quedan null
                    file.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    file.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                    return file;
                },
                folderId);
    }
}
