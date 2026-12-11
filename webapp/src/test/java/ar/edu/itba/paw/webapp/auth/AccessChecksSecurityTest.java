package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AccessChecksSecurityTest {

    private static final UUID MEDIC_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID PATIENT_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID RESOURCE_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");

    @Mock private ExamService examService;
    @Mock private AppointmentService appointmentService;
    @Mock private PatientService patientService;
    @Mock private MedicService medicService;
    @Mock private PrescriptionService prescriptionService;
    @Mock private RequestPrescriptionService requestPrescriptionService;
    @Mock private ScheduleService scheduleService;
    @Mock private FileService fileService;

    private AccessChecks checks;

    @Before
    public void setUp() {
        checks = new AccessChecks(examService, appointmentService, patientService, medicService,
                prescriptionService, requestPrescriptionService, scheduleService, fileService);
    }

    @Test
    public void medicCannotReadAnotherMedicsExam() {
        final Authentication medic = authentication(MEDIC_ID, "medic-a@example.com", "ROLE_MEDIC");
        when(examService.isOwnedByMedicUsername(RESOURCE_ID, medic.getName())).thenReturn(false);

        assertFalse(checks.canSeeExam(medic, RESOURCE_ID));
        verify(examService).isOwnedByMedicUsername(RESOURCE_ID, "medic-a@example.com");
    }

    @Test
    public void medicCanReadOwnExam() {
        final Authentication medic = authentication(MEDIC_ID, "medic-a@example.com", "ROLE_MEDIC");
        when(examService.isOwnedByMedicUsername(RESOURCE_ID, medic.getName())).thenReturn(true);

        assertTrue(checks.canSeeExam(medic, RESOURCE_ID));
    }

    @Test
    public void medicCannotReadAnotherMedicsPrescription() {
        final Authentication medic = authentication(MEDIC_ID, "medic-a@example.com", "ROLE_MEDIC");
        when(prescriptionService.isOwnedByMedicUsername(RESOURCE_ID, medic.getName())).thenReturn(false);

        assertFalse(checks.canAccessPrescription(medic, RESOURCE_ID));
        verify(prescriptionService).isOwnedByMedicUsername(RESOURCE_ID, "medic-a@example.com");
    }

    @Test
    public void patientCannotReadAnotherPatientsExam() {
        final Authentication patient = authentication(PATIENT_ID, "patient-a@example.com", "ROLE_PATIENT");
        when(examService.isOwnedByPatientUsername(RESOURCE_ID, patient.getName())).thenReturn(false);

        assertFalse(checks.canSeeExam(patient, RESOURCE_ID));
        verify(examService).isOwnedByPatientUsername(RESOURCE_ID, "patient-a@example.com");
    }

    @Test
    public void fileAccessUsesTheAuthenticatedPatientIdentity() {
        final Authentication patient = authentication(PATIENT_ID, "patient-a@example.com", "ROLE_PATIENT");
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        when(fileService.canAccess(eq(RESOURCE_ID), actor.capture())).thenReturn(true);

        assertTrue(checks.canAccessFile(patient, RESOURCE_ID));
        assertEquals(PATIENT_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.PATIENT, actor.getValue().getRole());
    }

    @Test
    public void unauthenticatedCallerCannotReachFileAuthorizationService() {
        assertFalse(checks.canAccessFile(null, RESOURCE_ID));
        verify(fileService, never()).canAccess(eq(RESOURCE_ID), org.mockito.ArgumentMatchers.any());
    }

    private Authentication authentication(final UUID roleId, final String email, final String role) {
        final PawUserDetails principal = new PawUserDetails(
                roleId, email, "", List.of(new SimpleGrantedAuthority(role)));
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }
}
