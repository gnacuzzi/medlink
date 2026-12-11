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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        final Map<UUID, RequestPrescription> requests = givenRequestStore();
        when(prescriptionService.findById(oldPrescriptionId)).thenReturn(Optional.of(oldPrescription));
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, " Need refill ");

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.requestRefill(command, PATIENT);

        // 3. Postcondiciones
        assertEquals(1, requests.size());
        RequestPrescription stored = requests.get(result.getId());
        assertNotNull(stored);
        assertEquals(oldPrescriptionId, stored.getOldPrescription().getId());
        assertEquals(PATIENT_ID, stored.getPatient().getId());
        assertEquals(MEDIC_ID, stored.getMedic().getId());
        assertEquals("Need refill", stored.getPatientReason());
        assertEquals(RequestPrescriptionStatus.PENDING, stored.getStatus());
    }

    @Test
    public void requestRefillRejectsPrescriptionOwnedByAnotherPatient() {
        // 1. Precondiciones
        final Map<UUID, RequestPrescription> requests = givenRequestStore();
        final UUID oldPrescriptionId = UUID.randomUUID();
        when(prescriptionService.findById(oldPrescriptionId))
                .thenReturn(Optional.of(prescription(oldPrescriptionId, UUID.randomUUID(), MEDIC_ID)));
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, "Need refill");

        // 2. Ejercitar la class under test
        assertThrows(ForbiddenOperationException.class,
                () -> requestPrescriptionService.requestRefill(command, PATIENT));

        // 3. Postcondiciones
        assertTrue(requests.isEmpty());
    }

    @Test
    public void requestRefillRejectsDuplicatePendingRequest() {
        // 1. Precondiciones
        final UUID oldPrescriptionId = UUID.randomUUID();
        final Prescription oldPrescription = prescription(oldPrescriptionId, PATIENT_ID, MEDIC_ID);
        final RequestPrescription pending = request(UUID.randomUUID(), RequestPrescriptionStatus.PENDING);
        pending.setOldPrescription(oldPrescription);
        pending.setPatientReason("Original request");
        final Map<UUID, RequestPrescription> requests = givenRequestStore(pending);
        when(prescriptionService.findById(oldPrescriptionId))
                .thenReturn(Optional.of(oldPrescription));
        when(requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, PATIENT_ID)).thenReturn(true);
        final CreateRequestPrescriptionCommand command =
                new CreateRequestPrescriptionCommand(oldPrescriptionId, "Need refill");

        // 2. Ejercitar la class under test
        assertThrows(ConflictException.class,
                () -> requestPrescriptionService.requestRefill(command, PATIENT));

        // 3. Postcondiciones
        assertEquals(1, requests.size());
        assertEquals("Original request", requests.get(pending.getId()).getPatientReason());
        assertEquals(RequestPrescriptionStatus.PENDING, requests.get(pending.getId()).getStatus());
    }

    @Test
    public void updateApprovesRequestAndResolvesStagedFiles() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final UUID stagedFileId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        final Map<UUID, RequestPrescription> requests = givenRequestStore(pending);
        final File staged = new File(stagedFileId, UUID.randomUUID(), "prescription.pdf",
                "%PDF-1.7".getBytes(), null, null);
        final Map<UUID, File> stagedFiles = new HashMap<>(Map.of(stagedFileId, staged));
        final Map<UUID, Prescription> prescriptions = givenIssuedPrescriptionStore(requests);
        when(fileService.findById(stagedFileId)).thenAnswer(invocation ->
                Optional.ofNullable(stagedFiles.get(invocation.getArgument(0))));
        lenient().doAnswer(invocation -> {
            List<UUID> ids = invocation.getArgument(0);
            ids.forEach(stagedFiles::remove);
            return null;
        }).when(fileService).discardStagedFiles(anyList());
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.APPROVED, " Description ", " Daily ",
                " Approved ", List.of(stagedFileId));

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.update(command, MEDIC, revision -> true);

        // 3. Postcondiciones
        assertEquals(requestId, result.getId());
        assertEquals(RequestPrescriptionStatus.APPROVED, result.getStatus());
        assertEquals("Approved", result.getDoctorNotes());
        assertEquals(RequestPrescriptionStatus.APPROVED, requests.get(requestId).getStatus());
        assertEquals("Approved", requests.get(requestId).getDoctorNotes());
        assertEquals(1, prescriptions.size());
        Prescription issued = prescriptions.get(requests.get(requestId).getNewPrescription().getId());
        assertNotNull(issued);
        assertEquals(issued.getId(), result.getNewPrescription().getId());
        assertEquals(PATIENT_ID, issued.getPatient().getId());
        assertEquals(MEDIC_ID, issued.getMedic().getId());
        assertEquals("Description", issued.getDescription());
        assertEquals("Daily", issued.getFrequency());
        assertEquals(1, issued.getPrescriptionFiles().size());
        File attachment = issued.getPrescriptionFiles().get(0);
        assertEquals(staged.getFilename(), attachment.getFilename());
        assertArrayEquals(staged.getFile(), attachment.getFile());
        assertTrue(stagedFiles.isEmpty());
    }

    @Test
    public void updateRejectsRequestAndReturnsUpdatedAggregate() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        final Map<UUID, RequestPrescription> requests = givenRequestStore(pending);
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null,
                " Insufficient information ", List.of());

        // 2. Ejercitar la class under test
        final RequestPrescription result = requestPrescriptionService.update(command, MEDIC, revision -> true);

        // 3. Postcondiciones
        assertEquals(requestId, result.getId());
        assertRejectedRequest(result);
        assertRejectedRequest(requests.get(requestId));
    }

    @Test
    public void updateRejectsMedicThatDoesNotOwnRequest() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription pending = request(requestId, RequestPrescriptionStatus.PENDING);
        pending.setMedic(new Medic(UUID.randomUUID()));
        final Map<UUID, RequestPrescription> requests = givenRequestStore(pending);
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null, "Rejected", List.of());

        // 2. Ejercitar la class under test
        assertThrows(ForbiddenOperationException.class,
                () -> requestPrescriptionService.update(command, MEDIC, revision -> true));

        // 3. Postcondiciones
        assertEquals(RequestPrescriptionStatus.PENDING, requests.get(requestId).getStatus());
        assertNull(requests.get(requestId).getDoctorNotes());
    }

    @Test
    public void updateRejectsNonPendingTransitionWithConflict() {
        // 1. Precondiciones
        final UUID requestId = UUID.randomUUID();
        final RequestPrescription approved = request(requestId, RequestPrescriptionStatus.APPROVED);
        approved.setDoctorNotes("Already approved");
        final Map<UUID, RequestPrescription> requests = givenRequestStore(approved);
        final UpdateRequestPrescriptionCommand command = new UpdateRequestPrescriptionCommand(
                requestId, RequestPrescriptionStatus.REJECTED, null, null, "Rejected", List.of());

        // 2. Ejercitar la class under test
        assertThrows(ConflictException.class,
                () -> requestPrescriptionService.update(command, MEDIC, revision -> true));

        // 3. Postcondiciones
        assertEquals(RequestPrescriptionStatus.APPROVED, requests.get(requestId).getStatus());
        assertEquals("Already approved", requests.get(requestId).getDoctorNotes());
    }

    @Test
    public void findAllTranslatesCompletedVirtualStatus() {
        // 1. Precondiciones
        final RequestPrescription approved = request(UUID.randomUUID(), RequestPrescriptionStatus.APPROVED);
        final RequestPrescription rejected = request(UUID.randomUUID(), RequestPrescriptionStatus.REJECTED);
        final PaginatedResult<RequestPrescription> completed =
                new PaginatedResult<>(List.of(approved, rejected), 2, 10, 1, 1);
        when(requestPrescriptionDao.findApprovedAndRejectedPaginated(PATIENT_ID, null, 1, 10))
                .thenReturn(completed);
        final RequestPrescriptionFilter filter = RequestPrescriptionFilter.completed(PATIENT_ID, null, 1, 10);

        // 2. Ejercitar la class under test
        final PaginatedResult<RequestPrescription> result = requestPrescriptionService.findAll(filter);

        // 3. Postcondiciones
        assertEquals(List.of(approved.getId(), rejected.getId()),
                result.getItems().stream().map(RequestPrescription::getId).toList());
        assertEquals(2, result.getTotalItems());
        assertEquals(1, result.getCurrentPage());
        assertEquals(10, result.getPageSize());
    }

    @Test
    public void findAllRejectsNullFilter() {
        assertThrows(InvalidParameterException.class, () -> requestPrescriptionService.findAll(null));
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

    private Map<UUID, RequestPrescription> givenRequestStore(RequestPrescription... initial) {
        Map<UUID, RequestPrescription> requests = new HashMap<>();
        for (RequestPrescription request : initial) {
            requests.put(request.getId(), request);
        }
        lenient().when(requestPrescriptionDao.findByIdForUpdate(any(UUID.class))).thenAnswer(invocation ->
                Optional.ofNullable(requests.get(invocation.getArgument(0))));
        lenient().when(requestPrescriptionDao.create(any(UUID.class), any(UUID.class), any(UUID.class), anyString()))
                .thenAnswer(invocation -> {
                    UUID patientId = invocation.getArgument(1);
                    UUID medicId = invocation.getArgument(2);
                    RequestPrescription saved = request(UUID.randomUUID(), RequestPrescriptionStatus.PENDING);
                    saved.setOldPrescription(prescription(invocation.getArgument(0), patientId, medicId));
                    saved.setPatient(new Patient(patientId));
                    saved.setMedic(new Medic(medicId));
                    saved.setPatientReason(invocation.getArgument(3));
                    requests.put(saved.getId(), saved);
                    return saved;
                });
        lenient().when(requestPrescriptionDao.rejectRequest(any(UUID.class), anyString())).thenAnswer(invocation -> {
            RequestPrescription saved = requests.get(invocation.getArgument(0));
            saved.setStatus(RequestPrescriptionStatus.REJECTED);
            saved.setDoctorNotes(invocation.getArgument(1));
            return saved;
        });
        return requests;
    }

    private Map<UUID, Prescription> givenIssuedPrescriptionStore(Map<UUID, RequestPrescription> requests) {
        Map<UUID, Prescription> prescriptions = new HashMap<>();
        when(prescriptionService.create(any(UUID.class), any(UUID.class), anyString(), anyString(), anyList(), isNull()))
                .thenAnswer(invocation -> {
                    Prescription issued = prescription(UUID.randomUUID(), invocation.getArgument(0), invocation.getArgument(1));
                    issued.setDescription(invocation.getArgument(2));
                    issued.setFrequency(invocation.getArgument(3));
                    issued.setPrescriptionFiles(List.copyOf(invocation.<List<File>>getArgument(4)));
                    prescriptions.put(issued.getId(), issued);
                    return issued;
                });
        when(requestPrescriptionDao.approveRequest(any(UUID.class), any(UUID.class), anyString())).thenAnswer(invocation -> {
            RequestPrescription saved = requests.get(invocation.getArgument(0));
            saved.setNewPrescription(prescriptions.get(invocation.getArgument(1)));
            saved.setStatus(RequestPrescriptionStatus.APPROVED);
            saved.setDoctorNotes(invocation.getArgument(2));
            return saved;
        });
        return prescriptions;
    }

    private static void assertRejectedRequest(RequestPrescription request) {
        assertEquals(RequestPrescriptionStatus.REJECTED, request.getStatus());
        assertEquals("Insufficient information", request.getDoctorNotes());
        assertNull(request.getNewPrescription());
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
