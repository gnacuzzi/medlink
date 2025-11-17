package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.RequestPrescriptionDao;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.RequestPrescriptionNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestPrescriptionServiceImplTest {

    @InjectMocks
    private RequestPrescriptionServiceImpl requestPrescriptionService;

    @Mock
    private RequestPrescriptionDao requestPrescriptionDaoMock;

    @Mock
    private PatientService patientServiceMock;

    @Mock
    private PrescriptionService prescriptionServiceMock;


    @Test
    public void testRequestRefillSuccess() {
        // 1. Precondiciones
        UUID oldId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();

        Prescription old = new Prescription();
        old.setId(oldId);
        Medic medic = new Medic(); medic.setId(UUID.randomUUID());
        old.setMedic(medic);

        when(prescriptionServiceMock.findById(oldId)).thenReturn(Optional.of(old));
        when(requestPrescriptionDaoMock.existsPendingForPrescription(oldId, patientId)).thenReturn(false);
        Patient patient = new Patient(); patient.setId(patientId);
        when(patientServiceMock.findById(patientId)).thenReturn(Optional.of(patient));

        RequestPrescription created = new RequestPrescription();
        created.setId(UUID.randomUUID());
        when(requestPrescriptionDaoMock.create(oldId, patientId, medic.getId(), "Need refill")).thenReturn(created);

        // 2. Ejecución
        RequestPrescription res = requestPrescriptionService.requestRefill(oldId, patientId, "Need refill");

        // 3. PostCondiciones
        assertNotNull(res);
    }

    @Test
    public void testRequestRefillFail() {
        // 1. Precondiciones
        UUID oldId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();

        when(prescriptionServiceMock.findById(oldId)).thenReturn(Optional.empty());
        assertThrows(InvalidParameterException.class, () -> requestPrescriptionService.requestRefill(oldId, patientId, "r"));

        Prescription old = new Prescription(); old.setId(oldId);
        when(prescriptionServiceMock.findById(oldId)).thenReturn(Optional.of(old));
        when(requestPrescriptionDaoMock.existsPendingForPrescription(oldId, patientId)).thenReturn(true);

        // 2. Ejecución y 3. PostCondiciones
        assertThrows(ConflictException.class, () -> requestPrescriptionService.requestRefill(oldId, patientId, "r"));
    }

    @Test
    public void testApproveSuccess() {
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        UUID newPrescId = UUID.randomUUID();

        RequestPrescription req = new RequestPrescription();
        req.setId(requestId);
        req.setStatus(RequestPrescriptionStatus.PENDING);
        Patient patient = new Patient(); patient.setId(UUID.randomUUID());
        Medic medic = new Medic(); medic.setId(UUID.randomUUID());
        req.setPatient(patient);
        req.setMedic(medic);

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req)).thenReturn(Optional.of(req));

        Prescription created = new Prescription(); created.setId(newPrescId);
        when(prescriptionServiceMock.create(eq(patient.getId()), eq(medic.getId()), anyString(), anyString(), anyList(), isNull()))
                .thenReturn(created);

        // 2. Ejecución
        RequestPrescription requestPrescription = requestPrescriptionService.approve(requestId, "desc", "freq", "notes", java.util.List.of());

        // 3. PostCondiciones
        assertNotNull(requestPrescription);
    }

    @Test
    public void testApproveFail() {
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.empty());

        // 2. Ejecución y 3. PostCondiciones
        assertThrows(RequestPrescriptionNotFoundException.class, () -> requestPrescriptionService.approve(requestId, "d", "f", "notes", java.util.List.of()));
    }

    @Test
    public void testRejectFail() {
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.empty());
        assertThrows(RequestPrescriptionNotFoundException.class, () -> requestPrescriptionService.reject(requestId, "x"));

        RequestPrescription req = new RequestPrescription(); req.setId(requestId); req.setStatus(RequestPrescriptionStatus.APPROVED);
        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req));

        // 2. Ejecución y 3. PostCondiciones
        assertThrows(IllegalStateException.class, () -> requestPrescriptionService.reject(requestId, "x"));
    }

    @Test
    public void testCanMedicAccessByUsernameTrue(){
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        RequestPrescription req = new RequestPrescription();
        req.setId(requestId);
        Medic medic = new Medic();
        medic.setId(UUID.randomUUID());
        User medicUser = new ar.edu.itba.paw.model.User();
        medicUser.setEmail("medic@example.com");
        medic.setUser(medicUser);
        req.setMedic(medic);

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req));

        // 2. Ejecución
        boolean result = requestPrescriptionService.canMedicAccessByUsername(requestId, "medic@example.com");

        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testCanMedicAccessByUsernameFalse(){
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        RequestPrescription req = new RequestPrescription();
        req.setId(requestId);
        Medic medic = new Medic(); medic.setId(UUID.randomUUID());
        User medicUser = new ar.edu.itba.paw.model.User();
        medicUser.setEmail("othermedic@example.com");
        medic.setUser(medicUser);
        req.setMedic(medic);

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req));

        // 2. Ejecución
        boolean result = requestPrescriptionService.canMedicAccessByUsername(requestId, "medic@example.com");

        // 3. Postcondiciones
        assertFalse(result);
    }

    @Test
    public void testCanPatientAccessByUsernameTrue(){
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        RequestPrescription req = new RequestPrescription();
        req.setId(requestId);
        Patient patient = new Patient(); patient.setId(UUID.randomUUID());
        User patientUser = new ar.edu.itba.paw.model.User();
        patientUser.setEmail("patient@example.com");
        patient.setUser(patientUser);
        req.setPatient(patient);

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req));

        // 2. Ejecución
        boolean result = requestPrescriptionService.canPatientAccessByUsername(requestId, "patient@example.com");

        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testCanPatientAccessByUsernameFalse(){
        // 1. Precondiciones
        UUID requestId = UUID.randomUUID();
        RequestPrescription req = new RequestPrescription();
        req.setId(requestId);
        Patient patient = new Patient(); patient.setId(UUID.randomUUID());
        User patientUser = new ar.edu.itba.paw.model.User();
        patientUser.setEmail("otherpatient@example.com");
        patient.setUser(patientUser);
        req.setPatient(patient);

        when(requestPrescriptionDaoMock.findById(requestId)).thenReturn(Optional.of(req));

        // 2. Ejecución
        boolean result = requestPrescriptionService.canPatientAccessByUsername(requestId, "patient@example.com");

        // 3. Postcondiciones
        assertFalse(result);
    }


}
