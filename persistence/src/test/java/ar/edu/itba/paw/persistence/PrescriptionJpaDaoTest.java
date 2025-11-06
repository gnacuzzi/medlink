package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestFile;
import static ar.edu.itba.paw.persistence.TestUtils.insertTestFolder;
import static org.junit.Assert.*;
import static org.junit.Assert.assertFalse;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PrescriptionJpaDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PrescriptionDao prescriptionDao;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID getMedicId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT m.id FROM medics m JOIN users u ON m.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "albert@example.com"
                )
        );
    }

    private UUID getMedicId2() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT m.id FROM medics m JOIN users u ON m.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "carlos@example.com"
                )
        );
    }

    private UUID getPatientId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT p.id FROM patients p JOIN users u ON p.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "marie@example.com"
                )
        );
    }

    private UUID getPatientId2() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT p.id FROM patients p JOIN users u ON p.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "luis@example.com"
                )
        );
    }

    private UUID getPrescriptionId() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
            "SELECT pr.id FROM prescriptions pr JOIN medics m ON pr.medic_id = m.id JOIN users u1 ON m.user_id = u1.id JOIN patients p ON pr.patient_id = p.id JOIN users u2 ON p.user_id = u2.id WHERE u1.email = ? AND u2.email = ?",
                        String.class,
                        "albert@example.com",
                        "marie@example.com"
                )
        );
    }

    private UUID getAppointmentId() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT a.id FROM appointments a JOIN medics m ON a.medic_id = m.id JOIN users u1 ON m.user_id = u1.id JOIN patients p ON a.patient_id = p.id JOIN users u2 ON p.user_id = u2.id WHERE u1.email = ? AND u2.email = ?",
                        String.class,
                        "albert@example.com",
                        "marie@example.com"
                )
        );
    }

    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();
        UUID prescriptionFolderId = insertTestFolder(jdbcTemplate);

        Prescription prescription = new Prescription();
        prescription.setDescription("Take one tablet");
        prescription.setFrequency("Once a day");

        ar.edu.itba.paw.model.Patient patient = new ar.edu.itba.paw.model.Patient();
        patient.setId(patientId);
        prescription.setPatient(patient);

        ar.edu.itba.paw.model.Medic medic = new ar.edu.itba.paw.model.Medic();
        medic.setId(medicId);
        prescription.setMedic(medic);

        // 2. Ejercitar la class under test
        Prescription created = prescriptionDao.create(prescription, prescriptionFolderId);
        em.flush();

        // 3. Postcondiciones
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(patientId, created.getPatient().getId());
        assertEquals(medicId, created.getMedic().getId());
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "prescriptions"));
        int createdCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "prescriptions", "id = '" + created.getId().toString() + "'");
        assertEquals(1, createdCount);
        Map<String, Object> dbRow = jdbcTemplate.queryForMap(
            "SELECT description, frequency, patient_id, medic_id FROM prescriptions WHERE id = ?",
            created.getId().toString()
        );
        assertNotNull(dbRow);
        assertEquals("Take one tablet", dbRow.get("description"));
        assertEquals("Once a day", dbRow.get("frequency"));
        assertEquals(patientId, dbRow.get("patient_id"));
        assertEquals(medicId, dbRow.get("medic_id"));
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID prescriptionId = getPrescriptionId();

        Prescription updated = new Prescription();
        updated.setDescription("Updated desc");
        updated.setFrequency("Twice a day");

        // 2. Ejercitar la class under test
        Prescription res = prescriptionDao.update(prescriptionId, updated);
        em.flush();

        // 3. Postcondiciones
        assertNotNull(res);
        assertEquals(prescriptionId, res.getId());
        assertEquals("Updated desc", res.getDescription());
        assertEquals("Twice a day", res.getFrequency());
        Map<String, Object> dbRow = jdbcTemplate.queryForMap(
            "SELECT description, frequency FROM prescriptions WHERE id = ?",
            prescriptionId.toString()
        );
        assertNotNull(dbRow);
        assertEquals("Updated desc", dbRow.get("description"));
        assertEquals("Twice a day", dbRow.get("frequency"));
        int updatedCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "prescriptions",
            "id = '" + prescriptionId.toString() + "' AND description = '" + "Updated desc".replace("'", "''") + "' AND frequency = '" + "Twice a day".replace("'", "''") + "'"
        );
        assertEquals(1, updatedCount);
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID prescriptionId = getPrescriptionId();

        // 2. Ejercitar la class under test
        prescriptionDao.delete(prescriptionId);
        em.flush();

        // 3. Postcondiciones
        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "prescriptions"));
        int deletedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "prescriptions", "id = '" + prescriptionId.toString() + "'");
        assertEquals(0, deletedCount);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID prescriptionId = getPrescriptionId();

        // 2. Ejercitar la class under test
        Prescription found = prescriptionDao.findById(prescriptionId);

        // 3. Postcondiciones
        assertNotNull(found);
        assertEquals(prescriptionId, found.getId());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones
        UUID invalidId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Prescription prescription = prescriptionDao.findById(invalidId);

        //3. Postcondiciones
        assertNull(prescription);
    }

    @Rollback
    @Test
    public void testFindByAppointmentIdSuccess(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();

        // 2. Ejercitar la class under test
        List<Prescription> list = prescriptionDao.findAll(appointmentId, null, null);

        // 3. Postcondiciones
        assertNotNull(list);
        assertEquals(1, list.size());
    }

    @Rollback
    @Test
    public void testFindByAppointmentIdNoResults(){
        // 1. Precondiciones
        UUID randomAppointment = UUID.randomUUID();

        // 2. Ejercitar la class under test
        List<Prescription> list = prescriptionDao.findAll(randomAppointment, null, null);

        // 3. Postcondiciones
        assertNotNull(list);
        assertEquals(0, list.size());
    }

    @Rollback
    @Test
    public void testFindByPatientSuccess(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        List<Prescription> list = prescriptionDao.findAll(null, patientId, null);

        // 3. Postcondiciones
        assertNotNull(list);
        assertEquals(2, list.size());
    }

    @Rollback
    @Test
    public void testFindByPatientNoResults(){
        // 1. Precondiciones
        UUID randomPatient = UUID.randomUUID();

        // 2. Ejercitar la class under test
        List<Prescription> list = prescriptionDao.findAll(null, randomPatient, null);

        // 3. Postcondiciones
        assertNotNull(list);
        assertEquals(0, list.size());
    }

    @Rollback
    @Test
    public void testGetPrescriptionFolderId(){
        // 1. Precondiciones
        UUID prescriptionId = getPrescriptionId();

        // 2. Ejercitar la class under test
        UUID folderId = prescriptionDao.getPrescriptionFolderId(prescriptionId);

        // 3. Postcondiciones
        assertNotNull(folderId);
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000004"), folderId);
    }

    @Rollback
    @Test
    public void testFindPrescriptionsWithMultipleFilters(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();
        UUID patientId = getPatientId1();
        UUID targetId = getPrescriptionId();

        // 2. Ejercitar la class under test
        List<Prescription> result = prescriptionDao.findAll(appointmentId, patientId, false);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        Prescription pres = result.get(0);
        assertEquals(targetId, pres.getId());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Prescription> page1 = prescriptionDao.findAllPaginated(null, patientId, null, 1, 1, null);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(1, page1.getItems().size());
        assertEquals(2, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationPage2(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Prescription> page2 = prescriptionDao.findAllPaginated(null, patientId, null, 2, 1, null);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameSuccess(){
        // 1. Precondiciones
        byte[] content = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000004"), "presc-file.pdf", content);

        // 2. Ejercitar la class under test
        boolean isOwned = prescriptionDao.isFileOwnedByPatientUsername(fileId, "marie@example.com");

        // 3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameInvalid(){
        // 1. Precondiciones
        byte[] content = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000004"), "presc-file.pdf", content);

        // 2. Ejercitar la class under test
        boolean isOwned = prescriptionDao.isFileOwnedByPatientUsername(fileId, "wrong@example.com");

        // 3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByMedicUsernameSuccess(){
        // 1. Precondiciones
        byte[] content = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000004"), "presc-file.pdf", content);

        // 2. Ejercitar la class under test
        boolean isOwned = prescriptionDao.isFileOwnedByMedicUsername(fileId, "albert@example.com");

        // 3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByMedicUsernameInvalid(){
        // 1. Precondiciones
        byte[] content = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000004"), "presc-file.pdf", content);

        // 2. Ejercitar la class under test
        boolean isOwned = prescriptionDao.isFileOwnedByMedicUsername(fileId, "wrong@example.com");

        // 3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testHasPrescriptionBetweenMedicAndPatientTrue(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        boolean has = prescriptionDao.hasPrescriptionBetweenMedicAndPatient(patientId, "albert@example.com");

        // 3. Postcondiciones
        assertTrue(has);
    }

    @Rollback
    @Test
    public void testHasPrescriptionBetweenMedicAndPatientFalse(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        boolean has = prescriptionDao.hasPrescriptionBetweenMedicAndPatient(patientId, "noone@example.com");

        // 3. Postcondiciones
        assertFalse(has);
    }



}
