package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateRequestPrescriptionCommand;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionDao;
import ar.edu.itba.paw.interfaces.UpdateRequestPrescriptionCommand;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestPrescriptionServiceImplTest {

    private static final UUID PATIENT_ID = UUID.randomUUID();
    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final AuthenticatedActor PATIENT =
            new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);
    private static final AuthenticatedActor MEDIC =
            new AuthenticatedActor(MEDIC_ID, AuthenticatedActor.Role.MEDIC);

    @InjectMocks private RequestPrescriptionServiceImpl requestPrescriptionService;
    @Mock private RequestPrescriptionDao requestPrescriptionDao;
    @Mock private PrescriptionService prescriptionService;
    @Mock private FileService fileService;

    @Test
    public void requestRefillUsesAuthenticatedPatientAndPrescriptionMedic() {
        // 1. Precondiciones
        final UUID oldPrescriptionId = UUID.randomUUID();
        final Prescription oldPrescription = prescription(oldPrescriptionId, PATIENT_ID, MEDIC_ID);
        final RequestPrescription expected = request(UUID.randomUUID(), RequestPrescriptionStatus.PENDING);
        when(prescriptionService.findById(oldPrescriptionId)).thenReturn(Optional.of(oldPrescription));
        when(requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, PATIENT_ID)).thenReturn(false);
        when(requestPrescriptionDao.create(oldPrescriptionId, PATIENT_ID, MEDIC_ID, "Need refill"))
                .thenReturn(expected);
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, " Need refill ");

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.requestRefill(command, PATIENT);

        // 3. Postcondiciones
        assertSame(expected, result);
        verify(requestPrescriptionDao).create(oldPrescriptionId, PATIENT_ID, MEDIC_ID, "Need refill");
    }

    @Test
    public void requestRefillRejectsPrescriptionOwnedByAnotherPatient() {
        // 1. Precondiciones
        final UUID oldPrescriptionId = UUID.randomUUID();
        when(prescriptionService.findById(oldPrescriptionId))
                .thenReturn(Optional.of(prescription(oldPrescriptionId, UUID.randomUUID(), MEDIC_ID)));
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, "Need refill");

        // 2. Ejercitar la class under test
        assertThrows(ForbiddenOperationException.class,
                () -> requestPrescriptionService.requestRefill(command, PATIENT));

        // 3. Postcondiciones
        verify(requestPrescriptionDao, never()).create(any(), any(), any(), anyString());
    }

    @Test
    public void requestRefillRejectsDuplicatePendingRequest() {
        // 1. Precondiciones
        final UUID oldPrescriptionId = UUID.randomUUID();
        when(prescriptionService.findById(oldPrescriptionId))
                .thenReturn(Optional.of(prescription(oldPrescriptionId, PATIENT_ID, MEDIC_ID)));
        when(requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, PATIENT_ID)).thenReturn(true);
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, "Need refill");

        // 2. Ejercitar la class under test
        assertThrows(ConflictException.class,
                () -> requestPrescriptionService.requestRefill(command, PATIENT));

        // 3. Postcondiciones
        verify(requestPrescriptionDao, never()).create(any(), any(), any(), anyString());
    }

    @Test
    public void updateApprovesRequestAndResolvesStagedFiles() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final UUID stagedFileId = UUID.randomUUID();
        final UUID newPrescriptionId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        final RequestPrescription approved = request(requestId, RequestPrescriptionStatus.APPROVED);
        final File staged = new File(stagedFileId, UUID.randomUUID(), "prescription.pdf",
                "%PDF-1.7".getBytes(), null, null);
        final Prescription created = new Prescription();
        created.setId(newPrescriptionId);
        when(requestPrescriptionDao.findById(requestId)).thenReturn(Optional.of(pending));
        when(fileService.findById(stagedFileId)).thenReturn(Optional.of(staged));
        when(prescriptionService.create(eq(PATIENT_ID), eq(MEDIC_ID), eq("Description"), eq("Daily"),
                anyList(), isNull())).thenReturn(created);
        when(requestPrescriptionDao.approveRequest(requestId, newPrescriptionId, "Approved"))
                .thenReturn(approved);
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.APPROVED, " Description ", " Daily ",
                " Approved ", List.of(stagedFileId));

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.update(command, MEDIC);

        // 3. Postcondiciones
        assertSame(approved, result);
        final ArgumentCaptor<List<File>> files = ArgumentCaptor.forClass(List.class);
        verify(prescriptionService).create(
                eq(PATIENT_ID), eq(MEDIC_ID), eq("Description"), eq("Daily"), files.capture(), isNull());
        assertEquals("prescription.pdf", files.getValue().get(0).getFilename());
        verify(fileService).discardStagedFiles(List.of(stagedFileId));
    }

    @Test
    public void updateRejectsRequestAndReturnsUpdatedAggregate() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        final RequestPrescription rejected = request(requestId, RequestPrescriptionStatus.REJECTED);
        when(requestPrescriptionDao.findById(requestId)).thenReturn(Optional.of(pending));
        when(requestPrescriptionDao.rejectRequest(requestId, "Insufficient information")).thenReturn(rejected);
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null,
                " Insufficient information ", List.of());

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.update(command, MEDIC);

        // 3. Postcondiciones
        assertSame(rejected, result);
        verify(requestPrescriptionDao).rejectRequest(requestId, "Insufficient information");
        verify(requestPrescriptionDao, times(1)).findById(requestId);
    }

    @Test
    public void updateRejectsMedicThatDoesNotOwnRequest() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        pending.setMedic(new Medic(UUID.randomUUID()));
        when(requestPrescriptionDao.findById(requestId)).thenReturn(Optional.of(pending));
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null, "Rejected", List.of());

        // 2. Ejercitar la class under test
        assertThrows(ForbiddenOperationException.class,
                () -> requestPrescriptionService.update(command, MEDIC));

        // 3. Postcondiciones
        verify(requestPrescriptionDao, never()).rejectRequest(any(), anyString());
    }

    @Test
    public void updateRejectsNonPendingTransitionWithConflict() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        when(requestPrescriptionDao.findById(requestId))
                .thenReturn(Optional.of(request(requestId, RequestPrescriptionStatus.APPROVED)));
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null, "Rejected", List.of());

        // 2. Ejercitar la class under test
        assertThrows(ConflictException.class,
                () -> requestPrescriptionService.update(command, MEDIC));

        // 3. Postcondiciones
        verify(requestPrescriptionDao, never()).rejectRequest(any(), anyString());
    }

    @Test
    public void findAllTranslatesCompletedVirtualStatus() {
        // 1. Precondiciones
        final PaginatedResult<RequestPrescription> expected =
                new PaginatedResult<>(List.of(), 0, 10, 1, 0);
        when(requestPrescriptionDao.findApprovedAndRejectedPaginated(PATIENT_ID, null, 1, 10))
                .thenReturn(expected);
        final RequestPrescriptionFilter filter = RequestPrescriptionFilter.completed(PATIENT_ID, null, 1, 10);

        // 2. Ejercitar la class under test
        final PaginatedResult<RequestPrescription> result = requestPrescriptionService.findAll(filter);

        // 3. Postcondiciones
        assertSame(expected, result);
        verify(requestPrescriptionDao, never()).findAll(any(), any(), any(), any(), anyInt(), anyInt());
    }

    @Test
    public void findAllRejectsNullFilter() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        assertThrows(InvalidParameterException.class, () -> requestPrescriptionService.findAll(null));

        // 3. Postcondiciones
        verifyZeroInteractions(requestPrescriptionDao);
    }

    @Test
    public void canMedicAccessByUsernameReturnsTrueForOwner() {
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription request = request(requestId, RequestPrescriptionStatus.PENDING);
        final User user = new User();
        user.setEmail("medic@example.com");
        request.getMedic().setUser(user);
        when(requestPrescriptionDao.findById(requestId)).thenReturn(Optional.of(request));

        final boolean result = requestPrescriptionService.canMedicAccessByUsername(requestId, "medic@example.com");

        assertTrue(result);
    }

    @Test
    public void canPatientAccessByUsernameReturnsFalseForStranger() {
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription request = request(requestId, RequestPrescriptionStatus.PENDING);
        final User user = new User();
        user.setEmail("patient@example.com");
        request.getPatient().setUser(user);
        when(requestPrescriptionDao.findById(requestId)).thenReturn(Optional.of(request));

        final boolean result = requestPrescriptionService.canPatientAccessByUsername(requestId, "other@example.com");

        assertFalse(result);
    }

    private Prescription prescription(final UUID id, final UUID patientId, final UUID medicId) {
        final Prescription prescription = new Prescription();
        prescription.setId(id);
        prescription.setPatient(new Patient(patientId));
        prescription.setMedic(new Medic(medicId));
        return prescription;
    }

    private RequestPrescription request(final UUID id, final RequestPrescriptionStatus status) {
        final RequestPrescription request = new RequestPrescription();
        request.setId(id);
        request.setPatient(new Patient(PATIENT_ID));
        request.setMedic(new Medic(MEDIC_ID));
        request.setStatus(status);
        return request;
    }
}
