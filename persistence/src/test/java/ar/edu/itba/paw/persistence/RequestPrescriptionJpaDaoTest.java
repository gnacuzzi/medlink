package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.RequestPrescriptionDao;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.util.Map;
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

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class RequestPrescriptionJpaDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RequestPrescriptionDao requestPrescriptionDao;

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

    private UUID getPatientId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT p.id FROM patients p JOIN users u ON p.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "marie@example.com"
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

    private UUID getPendingRequestId() {
    return UUID.fromString(
        jdbcTemplate.queryForObject(
            "SELECT rp.id FROM request_prescriptions rp JOIN prescriptions pr ON rp.old_prescription_id = pr.id JOIN medics m ON pr.medic_id = m.id JOIN users mu ON m.user_id = mu.id JOIN patients p ON rp.patient_id = p.id JOIN users pu ON p.user_id = pu.id WHERE mu.email = ? AND pu.email = ? AND rp.status = 'PENDING'",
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
        UUID oldPrescriptionId = getPrescriptionId();
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        RequestPrescription created = requestPrescriptionDao.create(oldPrescriptionId, patientId, medicId, "Need refill");
        em.flush();

        // 3. Postcondiciones
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "request_prescriptions"));

        int persistedValuesCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "request_prescriptions",
            "id = '" + created.getId().toString() + "'" +
            " AND old_prescription_id = '" + oldPrescriptionId + "'" +
            " AND medic_id = '" + medicId + "'" +
            " AND patient_id = '" + patientId + "'" +
            " AND patient_reason = 'Need refill'" +
            " AND status = '" + RequestPrescriptionStatus.PENDING.name() + "'"
        );
        assertEquals(1, persistedValuesCount);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID requestId = getPendingRequestId();

        // 2. Ejercitar la class under test
        Optional<RequestPrescription> found = requestPrescriptionDao.findById(requestId);

        // 3. Postcondiciones
        assertNotNull(found);
        assertEquals(requestId, found.get().getId());
    }

    @Rollback
    @Test
    public void testFindByPatientId(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(patientId, null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertEquals(2, page.getTotalItems());
        assertTrue(page.getItems().stream().allMatch(rp -> rp.getPatient().getId().equals(patientId)));
    }

    @Rollback
    @Test
    public void testFindByMedicId(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(null, medicId, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertTrue(page.getItems().size() >= 1);
        assertTrue(page.getItems().stream().allMatch(rp -> rp.getMedic().getId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindByOldPrescriptionId(){
        // 1. Precondiciones
        UUID oldPrescriptionId = getPrescriptionId();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(null, null, oldPrescriptionId, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertTrue(page.getItems().size() >= 1);
        assertTrue(page.getItems().stream().allMatch(rp -> rp.getOldPrescription().getId().equals(oldPrescriptionId)));
    }

    @Rollback
    @Test
    public void testFindByStatus(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> approved = requestPrescriptionDao.findAll(null, null, null, RequestPrescriptionStatus.APPROVED, 1, 10);

        // 3. Postcondiciones
        assertNotNull(approved);
        assertTrue(approved.getItems().size() >= 1);
        assertTrue(approved.getItems().stream().allMatch(rp -> rp.getStatus() == RequestPrescriptionStatus.APPROVED));
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones
        UUID invalidId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Optional<RequestPrescription> rp = requestPrescriptionDao.findById(invalidId);

        // 3. Postcondiciones
        assertFalse(rp.isPresent());
    }

    @Rollback
    @Test
    public void testFindByInvalidPatientId(){
        // 1. Precondiciones
        UUID invalid = UUID.randomUUID();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(invalid, null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertEquals(0, page.getItems().size());
    }

    @Rollback
    @Test
    public void testFindByInvalidMedicId(){
        // 1. Precondiciones
        UUID invalid = UUID.randomUUID();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(null, invalid, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertEquals(0, page.getItems().size());
    }

    @Rollback
    @Test
    public void testFindByInvalidOldPrescriptionId(){
        // 1. Precondiciones
        UUID invalid = UUID.randomUUID();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(null, null, invalid, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(page);
        assertEquals(0, page.getItems().size());
    }

    @Rollback
    @Test
    public void testFindByInvalidStatus(){
        // 1. Precondiciones

        // 2. Ejercitar the class under test
        PaginatedResult<RequestPrescription> page = requestPrescriptionDao.findAll(null, null, null, null, 999, 10);

        // 3. Postcondiciones
        assertNotNull(page);
    }

    @Rollback
    @Test
    public void testCountByPatient(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        int c = requestPrescriptionDao.count(patientId, null, null);

        // 3. Postcondiciones
        assertEquals(2, c);
    }

    @Rollback
    @Test
    public void testCountByMedic(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar the class under test
        int c = requestPrescriptionDao.count(null, medicId, null);

        // 3. Postcondiciones
        assertEquals(2, c);
    }

    @Rollback
    @Test
    public void testCountByStatusPending(){
        // 1. Precondiciones

        // 2. Ejercitar the class under test
        int pending = requestPrescriptionDao.count(null, null, RequestPrescriptionStatus.PENDING);

        // 3. Postcondiciones
        assertEquals(1, pending);
    }

    @Rollback
    @Test
    public void testCountByStatusApproved(){
        // 1. Precondiciones

        // 2. Ejercitar the class under test
        int approved = requestPrescriptionDao.count(null, null, RequestPrescriptionStatus.APPROVED);

        // 3. Postcondiciones
        assertEquals(1, approved);
    }

    @Rollback
    @Test
    public void testApproveRequest(){
        // 1. Precondiciones
        UUID requestId = getPendingRequestId();
        UUID oldPrescId = getPrescriptionId();

        UUID newPrescId = UUID.fromString(jdbcTemplate.queryForObject(
                                "SELECT id FROM prescriptions WHERE patient_id = (SELECT patient_id FROM prescriptions WHERE id = ?) AND id <> ? LIMIT 1",
                                String.class,
                                oldPrescId.toString(), oldPrescId.toString()
                            ));

        // 2. Ejercitar la class under test
        RequestPrescription updated = requestPrescriptionDao.approveRequest(requestId, newPrescId, "Approved note");
        em.flush();

        // 3. Postcondiciones
        assertNotNull(updated);
        assertEquals(RequestPrescriptionStatus.APPROVED, updated.getStatus());
        assertEquals(newPrescId, updated.getNewPrescription().getId());
        int updatedCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "request_prescriptions",
            "id = '" + requestId.toString() + "'" +
            " AND status = '" + RequestPrescriptionStatus.APPROVED.name() + "'" +
            " AND new_prescription_id = '" + newPrescId + "'"
        );
        assertEquals(1, updatedCount);
    }

    @Rollback
    @Test
    public void testApproveRequestReturnsNullForUnknownRequest() {
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        UUID prescriptionId = getPrescriptionId();

        // 2. Ejercitar la class under test
        RequestPrescription result = requestPrescriptionDao.approveRequest(
                requestId, prescriptionId, "Approved note");

        // 3. Postcondiciones
        assertNull(result);
    }

    @Rollback
    @Test
    public void testRejectRequest(){
        // 1. Precondiciones
        UUID requestId = getPendingRequestId();

        // 2. Ejercitar the class under test
        RequestPrescription updated = requestPrescriptionDao.rejectRequest(requestId, "Rejected because");
        em.flush();

        // 3. Postcondiciones
        assertNotNull(updated);
        assertEquals(RequestPrescriptionStatus.REJECTED, updated.getStatus());
        assertEquals("Rejected because", updated.getDoctorNotes());
        int rejectedCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "request_prescriptions",
            "id = '" + requestId.toString() + "'" +
            " AND status = '" + RequestPrescriptionStatus.REJECTED.name() + "'" +
            " AND doctor_notes = 'Rejected because'"
        );
        assertEquals(1, rejectedCount);
    }

    @Rollback
    @Test
    public void testRejectRequestReturnsNullForUnknownRequest() {
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        RequestPrescription result = requestPrescriptionDao.rejectRequest(requestId, "Rejected because");

        // 3. Postcondiciones
        assertNull(result);
    }

    @Rollback
    @Test
    public void testExistsPendingForPrescriptionTrue(){
        // 1. Precondiciones
        UUID oldPrescriptionId = getPrescriptionId();
        UUID patientId = getPatientId1();

        // 2. Ejercitar the class under test
        boolean exists = requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, patientId);

        // 3. Postcondiciones
        assertTrue(exists);
    }

    @Rollback
    @Test
    public void testExistsPendingForPrescriptionFalse(){
        // 1. Precondiciones

        // 2. Ejercitar the class under test
        boolean notExists = requestPrescriptionDao.existsPendingForPrescription(UUID.randomUUID(), UUID.randomUUID());

        // 3. Postcondiciones
        assertFalse(notExists);
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<RequestPrescription> page1 = requestPrescriptionDao.findAll(patientId, null, null, null, 1, 1);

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

        // 2. Ejercitar the class under test
        PaginatedResult<RequestPrescription> page2 = requestPrescriptionDao.findAll(patientId, null, null, null, 2, 1);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testFindPrescriptionsWithMultipleFilters(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();

        // 2. Ejercitar the class under test
        PaginatedResult<RequestPrescription> result = requestPrescriptionDao.findAll(patientId, medicId, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertTrue(result.getItems().size() >= 1);
        assertTrue(result.getItems().stream().allMatch(rp -> rp.getPatient().getId().equals(patientId) && rp.getMedic().getId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindApprovedAndRejectedRequests(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();

        // 2. Ejercitar the class under test
        PaginatedResult<RequestPrescription> result = requestPrescriptionDao.findApprovedAndRejectedPaginated(patientId, medicId,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertTrue(result.getItems().size() >= 1);
        assertTrue(result.getItems().stream().allMatch(rp -> rp.getPatient().getId().equals(patientId) && (rp.getStatus() == RequestPrescriptionStatus.APPROVED || rp.getStatus() == RequestPrescriptionStatus.REJECTED)));
    }

}
