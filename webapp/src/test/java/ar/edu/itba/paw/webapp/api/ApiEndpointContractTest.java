package ar.edu.itba.paw.webapp.api;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.DirectoryService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.PasswordResetConfirmationService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;
import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.dto.ApiDescriptorDto;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponseFilter;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiThrowableMapper;
import ar.edu.itba.paw.webapp.api.resource.ApiRootResource;
import ar.edu.itba.paw.webapp.api.resource.AppointmentResource;
import ar.edu.itba.paw.webapp.api.resource.AuthApiResource;
import ar.edu.itba.paw.webapp.api.resource.ExamResource;
import ar.edu.itba.paw.webapp.api.resource.MedicResource;
import ar.edu.itba.paw.webapp.api.resource.PasswordResetResource;
import ar.edu.itba.paw.webapp.api.resource.PatientResource;
import ar.edu.itba.paw.webapp.api.resource.PrescriptionResource;
import ar.edu.itba.paw.webapp.api.resource.RequestPrescriptionResource;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.glassfish.jersey.internal.MapPropertiesDelegate;
import org.glassfish.jersey.server.ApplicationHandler;
import org.glassfish.jersey.server.ContainerRequest;
import org.glassfish.jersey.server.ContainerResponse;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Contract tests that cross Jersey routing and content negotiation. */
public class ApiEndpointContractTest {

    private static final URI BASE_URI = URI.create("http://localhost/api/");
    private static final UUID MEDIC_ID = UUID.fromString("2c71bb6e-e700-4d51-8c5d-66641341744c");
    private static final UUID APPOINTMENT_ID = UUID.fromString("12100000-0000-0000-0000-000000000001");
    private static final UUID PATIENT_ID = UUID.fromString("12100000-0000-0000-0000-000000000002");
    private static final UUID CLINICAL_RESOURCE_ID = UUID.fromString("12100000-0000-0000-0000-000000000003");
    private static final String EXAM_PATH = "exams/" + CLINICAL_RESOURCE_ID;
    private static final String PRESCRIPTION_PATH = "prescriptions/" + CLINICAL_RESOURCE_ID;
    private static final String REQUEST_PATH = "prescription-requests/" + CLINICAL_RESOURCE_ID;
    private static final String EXAM_PATCH = "{\"resultComment\":\"Results reviewed\"}";
    private static final String REQUEST_PATCH = "{\"status\":\"REJECTED\",\"doctorNotes\":\"Follow-up required\"}";

    private ApplicationHandler application;
    private MedicService medicService;
    private AppointmentService appointmentService;
    private PatientService patientService;
    private ExamService examService;
    private PrescriptionService prescriptionService;
    private RequestPrescriptionService requestPrescriptionService;

    @Before
    public void setUp() {
        medicService = mock(MedicService.class);
        appointmentService = mock(AppointmentService.class);
        patientService = mock(PatientService.class);
        examService = mock(ExamService.class);
        prescriptionService = mock(PrescriptionService.class);
        requestPrescriptionService = mock(RequestPrescriptionService.class);
        final AuthenticationService authenticationService = mock(AuthenticationService.class);
        final PasswordResetService passwordResetService = mock(PasswordResetService.class);
        final PasswordResetConfirmationService confirmationService = mock(PasswordResetConfirmationService.class);
        final DirectoryService directoryService = mock(DirectoryService.class);
        when(confirmationService.confirmResetAndSignIn("opaque-token", "new-password"))
                .thenReturn(Optional.of(new AuthenticationTokens("access", "refresh", "Bearer", 900)));
        when(authenticationService.authenticate("patient@example.com", "new-password"))
                .thenReturn(new AuthenticationTokens("access", "refresh", "Bearer", 900));
        when(authenticationService.refresh("old-refresh"))
                .thenReturn(new AuthenticationTokens("new-access", "new-refresh", "Bearer", 900));
        final ResourceConfig config = new ResourceConfig()
                .register(ApiRootResource.class)
                .register(new AuthApiResource(authenticationService))
                .register(new PasswordResetResource(passwordResetService, confirmationService))
                .register(new MedicResource(medicService, directoryService))
                .register(new AppointmentResource(appointmentService))
                .register(new PatientResource(patientService, directoryService))
                .register(new ExamResource(examService))
                .register(new PrescriptionResource(prescriptionService))
                .register(new RequestPrescriptionResource(requestPrescriptionService))
                .register(ApiThrowableMapper.class)
                .register(ApiProblemResponseFilter.class);
        application = new ApplicationHandler(config);
    }

    @After
    public void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void medicDetailRevalidatesAnUnchangedVersionWith304() throws Exception {
        final Medic medic = new Medic(MEDIC_ID);
        medic.setUpdatedAt(LocalDateTime.of(2026, 11, 25, 10, 0));
        final String eTag = ApiCacheSupport.eTagOf(MEDIC_ID, medic.getUpdatedAt()).toString();
        when(medicService.findById(MEDIC_ID)).thenReturn(Optional.of(medic));

        final ContainerResponse response = getMedicDetail(eTag);

        assertEquals(304, response.getStatus());
        assertEquals(eTag, response.getHeaderString("ETag"));
        assertTrue(response.getHeaderString(HttpHeaders.CACHE_CONTROL).contains("private"));
        assertFalse(response.hasEntity());
    }

    @Test
    public void medicDetailReturnsANewVersionAfterAnEdit() throws Exception {
        final LocalDateTime previous = LocalDateTime.of(2026, 11, 25, 10, 0);
        final String previousETag = ApiCacheSupport.eTagOf(MEDIC_ID, previous).toString();
        final Medic updated = new Medic(MEDIC_ID);
        updated.setUpdatedAt(previous.plusMinutes(1));
        when(medicService.findById(MEDIC_ID)).thenReturn(Optional.of(updated));

        final ContainerResponse response = getMedicDetail(previousETag);

        assertEquals(200, response.getStatus());
        assertEquals(ApiCacheSupport.eTagOf(MEDIC_ID, updated.getUpdatedAt()).toString(),
                response.getHeaderString("ETag"));
        assertTrue(response.getHeaderString(HttpHeaders.CACHE_CONTROL).contains("private"));
        assertTrue(response.hasEntity());
    }

    private ContainerResponse getMedicDetail(final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("medics/" + MEDIC_ID),
                "GET", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON);
        request.header("If-None-Match", eTag);
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    @Test
    public void appointmentDetailRevalidatesAnUnchangedRepresentationWith304() throws Exception {
        appointmentWithPatient();
        final String eTag = getAppointmentDetail(null).getHeaderString("ETag");

        final ContainerResponse response = getAppointmentDetail(eTag);

        assertEquals(304, response.getStatus());
        assertEquals(eTag, response.getHeaderString("ETag"));
        assertTrue(response.getHeaderString(HttpHeaders.CACHE_CONTROL).contains("private"));
        assertFalse(response.hasEntity());
    }

    @Test
    public void appointmentDetailReturnsANewETagAfterPatientNameChanges() throws Exception {
        final Appointment appointment = appointmentWithPatient();
        final String eTag = getAppointmentDetail(null).getHeaderString("ETag");
        appointment.getPatient().getUser().setFirstName("Alicia");

        final ContainerResponse response = getAppointmentDetail(eTag);

        assertEquals(200, response.getStatus());
        assertNotEquals(eTag, response.getHeaderString("ETag"));
        assertTrue(response.hasEntity());
    }

    @Test
    public void appointmentPatchAcceptsTheCurrentDetailETag() throws Exception {
        final Appointment appointment = appointmentWithPatient();
        final String eTag = getAppointmentDetail(null).getHeaderString("ETag");
        stubConditionalCancellation(appointment);

        final ContainerResponse response = patchAppointment(eTag);

        assertEquals(204, response.getStatus());
    }

    @Test
    public void appointmentPatchRejectsAnETagFromBeforePatientNameChanged() throws Exception {
        final Appointment appointment = appointmentWithPatient();
        final String eTag = getAppointmentDetail(null).getHeaderString("ETag");
        appointment.getPatient().getUser().setFirstName("Alicia");
        stubConditionalCancellation(appointment);

        final ContainerResponse response = patchAppointment(eTag);

        assertProblem(response, 412);
    }

    private Appointment appointmentWithPatient() {
        authenticateMedic();
        final Patient patient = new Patient(PATIENT_ID);
        final User user = new User();
        user.setFirstName("Ana");
        user.setLastName("Perez");
        patient.setUser(user);
        final Appointment appointment = new Appointment(new Medic(MEDIC_ID), patient,
                LocalDateTime.now().plusDays(1), "Checkup");
        appointment.setId(APPOINTMENT_ID);
        appointment.setUpdatedAt(LocalDateTime.of(2026, 11, 25, 10, 0));
        when(appointmentService.findById(eq(APPOINTMENT_ID), any())).thenReturn(Optional.of(appointment));
        return appointment;
    }

    private void stubConditionalCancellation(final Appointment appointment) {
        doAnswer(invocation -> {
            final Predicate<Appointment> matches = invocation.getArgument(2);
            if (!matches.test(appointment)) {
                throw new StaleResourceException();
            }
            return null;
        }).when(appointmentService).cancel(any(), any(), any());
    }

    private ContainerResponse getAppointmentDetail(final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("appointments/" + APPOINTMENT_ID),
                "GET", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON);
        if (eTag != null) {
            request.header("If-None-Match", eTag);
        }
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private ContainerResponse patchAppointment(final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("appointments/" + APPOINTMENT_ID),
                "PATCH", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        request.header("If-Match", eTag);
        request.setEntityStream(new ByteArrayInputStream("{\"status\":\"CANCELLED\"}".getBytes(StandardCharsets.UTF_8)));
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    @Test
    public void patientDetailRevalidatesAnUnchangedAgeWith304() throws Exception {
        patientAtAge(29);
        final String eTag = getPatientDetail(null).getHeaderString("ETag");

        final ContainerResponse response = getPatientDetail(eTag);

        assertEquals(304, response.getStatus());
        assertEquals(eTag, response.getHeaderString("ETag"));
        assertFalse(response.hasEntity());
    }

    @Test
    public void patientDetailReturnsANewETagWhenOnlyTheAgeChanges() throws Exception {
        patientAtAge(29);
        final String eTag = getPatientDetail(null).getHeaderString("ETag");
        patientAtAge(30);

        final ContainerResponse response = getPatientDetail(eTag);

        assertEquals(200, response.getStatus());
        assertNotEquals(eTag, response.getHeaderString("ETag"));
        assertTrue(response.hasEntity());
    }

    @Test
    public void patientPatchAcceptsTheCurrentDetailETag() throws Exception {
        final Patient patient = patientAtAge(29);
        final String eTag = getPatientDetail(null).getHeaderString("ETag");
        stubConditionalPatientUpdate(patient);

        final ContainerResponse response = patchPatient(eTag);

        assertEquals(200, response.getStatus());
        assertNotEquals(eTag, response.getHeaderString("ETag"));
    }

    @Test
    public void patientPatchRejectsTheDetailETagFromBeforeTheBirthday() throws Exception {
        patientAtAge(29);
        final String eTag = getPatientDetail(null).getHeaderString("ETag");
        final Patient patient = patientAtAge(30);
        stubConditionalPatientUpdate(patient);

        final ContainerResponse response = patchPatient(eTag);

        assertProblem(response, 412);
    }

    private Patient patientAtAge(final int age) {
        when(patientService.canViewSensitiveData(PATIENT_ID, AuthenticatedActor.Role.PATIENT, PATIENT_ID,
                "patient@example.com")).thenReturn(true);
        final PawUserDetails principal = new PawUserDetails(PATIENT_ID, "patient@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_PATIENT")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        final Patient patient = new Patient(PATIENT_ID) {
            @Override
            public Integer getAge() {
                return age;
            }
        };
        final User user = new User();
        user.setDateOfBirth(LocalDate.of(1996, 11, 25));
        patient.setUser(user);
        patient.setUpdatedAt(LocalDateTime.of(2026, 11, 23, 10, 0));
        when(patientService.findById(PATIENT_ID)).thenReturn(Optional.of(patient));
        return patient;
    }

    private void stubConditionalPatientUpdate(final Patient patient) {
        when(patientService.update(any(), any(), any())).thenAnswer(invocation -> {
            final Predicate<Patient> matches = invocation.getArgument(2);
            if (!matches.test(patient)) {
                throw new StaleResourceException();
            }
            patient.setCoverageName("Coverage");
            return patient;
        });
    }

    private ContainerResponse getPatientDetail(final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("patients/" + PATIENT_ID),
                "GET", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON);
        if (eTag != null) {
            request.header("If-None-Match", eTag);
        }
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private ContainerResponse patchPatient(final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("patients/" + PATIENT_ID),
                "PATCH", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        request.header("If-Match", eTag);
        request.setEntityStream(new ByteArrayInputStream("{\"coverageName\":\"Coverage\"}".getBytes(StandardCharsets.UTF_8)));
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    @Test
    public void examDetailReturnsANewETagWhenTheAppointmentLinkDisappears() throws Exception {
        final Exam exam = linkedExam();
        final String previousTag = getClinicalDetail(EXAM_PATH, null).getHeaderString("ETag");
        exam.setAppointment(null);

        final ContainerResponse response = getClinicalDetail(EXAM_PATH, previousTag);

        assertNewClinicalDetail(response, previousTag);
    }

    @Test
    public void prescriptionDetailReturnsANewETagWhenTheAppointmentLinkDisappears() throws Exception {
        authenticateMedic();
        final Prescription prescription = new Prescription();
        prescription.setId(CLINICAL_RESOURCE_ID);
        prescription.setAppointment(appointmentLink());
        when(prescriptionService.findById(eq(CLINICAL_RESOURCE_ID), any())).thenReturn(Optional.of(prescription));
        final String previousTag = getClinicalDetail(PRESCRIPTION_PATH, null).getHeaderString("ETag");
        prescription.setAppointment(null);

        final ContainerResponse response = getClinicalDetail(PRESCRIPTION_PATH, previousTag);

        assertNewClinicalDetail(response, previousTag);
    }

    @Test
    public void prescriptionRequestDetailReturnsANewETagWhenTheNewPrescriptionLinkDisappears() throws Exception {
        final RequestPrescription refill = prescriptionRequest();
        final Prescription replacement = new Prescription();
        replacement.setId(UUID.randomUUID());
        refill.setNewPrescription(replacement);
        refill.setStatus(RequestPrescriptionStatus.APPROVED);
        final String previousTag = getClinicalDetail(REQUEST_PATH, null).getHeaderString("ETag");
        refill.setNewPrescription(null);

        final ContainerResponse response = getClinicalDetail(REQUEST_PATH, previousTag);

        assertNewClinicalDetail(response, previousTag);
    }

    @Test
    public void examPatchAcceptsTheCurrentDetailETag() throws Exception {
        final Exam exam = linkedExam();
        final String previousTag = getClinicalDetail(EXAM_PATH, null).getHeaderString("ETag");
        stubExamUpdate(exam);

        final ContainerResponse response = patchClinicalDetail(EXAM_PATH, previousTag, EXAM_PATCH);

        assertNewClinicalDetail(response, previousTag);
    }

    @Test
    public void examPatchRejectsTheETagFromBeforeTheAppointmentLinkDisappeared() throws Exception {
        final Exam exam = linkedExam();
        final String previousTag = getClinicalDetail(EXAM_PATH, null).getHeaderString("ETag");
        exam.setAppointment(null);
        stubExamUpdate(exam);

        final ContainerResponse response = patchClinicalDetail(EXAM_PATH, previousTag, EXAM_PATCH);

        assertProblem(response, 412);
    }

    @Test
    public void prescriptionRequestPatchAcceptsTheCurrentDetailETag() throws Exception {
        final RequestPrescription refill = prescriptionRequest();
        final String previousTag = getClinicalDetail(REQUEST_PATH, null).getHeaderString("ETag");
        stubPrescriptionRequestUpdate(refill);

        final ContainerResponse response = patchClinicalDetail(REQUEST_PATH, previousTag, REQUEST_PATCH);

        assertNewClinicalDetail(response, previousTag);
    }

    @Test
    public void prescriptionRequestPatchRejectsAnObsoleteDetailETag() throws Exception {
        final RequestPrescription refill = prescriptionRequest();
        final String previousTag = getClinicalDetail(REQUEST_PATH, null).getHeaderString("ETag");
        refill.setDoctorNotes("Previously reviewed");
        stubPrescriptionRequestUpdate(refill);

        final ContainerResponse response = patchClinicalDetail(REQUEST_PATH, previousTag, REQUEST_PATCH);

        assertProblem(response, 412);
    }

    private Exam linkedExam() {
        authenticateMedic();
        final Exam exam = new Exam();
        exam.setId(CLINICAL_RESOURCE_ID);
        exam.setAppointment(appointmentLink());
        when(examService.findById(eq(CLINICAL_RESOURCE_ID), any())).thenReturn(Optional.of(exam));
        return exam;
    }

    private Appointment appointmentLink() {
        final Appointment appointment = new Appointment();
        appointment.setId(APPOINTMENT_ID);
        return appointment;
    }

    private RequestPrescription prescriptionRequest() {
        authenticateMedic();
        final RequestPrescription refill = new RequestPrescription();
        refill.setId(CLINICAL_RESOURCE_ID);
        refill.setStatus(RequestPrescriptionStatus.PENDING);
        when(requestPrescriptionService.findById(eq(CLINICAL_RESOURCE_ID), any())).thenReturn(Optional.of(refill));
        return refill;
    }

    private void stubExamUpdate(final Exam exam) {
        when(examService.update(any(), any(), any())).thenAnswer(invocation -> {
            final Predicate<Exam> matches = invocation.getArgument(2);
            if (!matches.test(exam)) {
                throw new StaleResourceException();
            }
            exam.setResultResponse("Results reviewed");
            return exam;
        });
    }

    private void stubPrescriptionRequestUpdate(final RequestPrescription refill) {
        when(requestPrescriptionService.update(any(), any(), any())).thenAnswer(invocation -> {
            final Predicate<RequestPrescription> matches = invocation.getArgument(2);
            if (!matches.test(refill)) {
                throw new StaleResourceException();
            }
            refill.setStatus(RequestPrescriptionStatus.REJECTED);
            return refill;
        });
    }

    private ContainerResponse getClinicalDetail(final String path, final String eTag) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve(path), "GET", null,
                new MapPropertiesDelegate());
        request.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON);
        if (eTag != null) {
            request.header("If-None-Match", eTag);
        }
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private ContainerResponse patchClinicalDetail(final String path, final String eTag, final String body) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve(path), "PATCH", null,
                new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        request.header("If-Match", eTag);
        request.setEntityStream(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private void assertNewClinicalDetail(final ContainerResponse response, final String previousTag) {
        assertEquals(200, response.getStatus());
        assertNotNull(previousTag);
        assertNotNull(response.getHeaderString("ETag"));
        assertNotEquals(previousTag, response.getHeaderString("ETag"));
        assertTrue(response.hasEntity());
    }

    @Test
    public void patchWithoutIfMatchReturnsProblem428() throws Exception {
        authenticateMedic();

        assertProblem(patchMedic(null), 428);
    }

    @Test
    public void patchWithAnObsoleteIfMatchReturnsProblem412() throws Exception {
        authenticateMedic();
        when(medicService.update(any(), any(), any())).thenAnswer(invocation -> {
            final Predicate<LocalDateTime> matches = invocation.getArgument(2);
            if (!matches.test(LocalDateTime.of(2026, 11, 25, 10, 0))) {
                throw new StaleResourceException();
            }
            throw new AssertionError("An obsolete ETag was accepted");
        });

        assertProblem(patchMedic("\"old-tag\""), 412);
    }

    private void authenticateMedic() {
        final PawUserDetails principal = new PawUserDetails(MEDIC_ID, "medic@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private ContainerResponse patchMedic(final String ifMatch) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("medics/" + MEDIC_ID),
                "PATCH", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        if (ifMatch != null) {
            request.header("If-Match", ifMatch);
        }
        request.setEntityStream(new ByteArrayInputStream("{\"specialty\":\"Cardiología\"}"
                .getBytes(StandardCharsets.UTF_8)));
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    @Test
    public void rootNegotiatesTheVersionedVendorRepresentation() throws Exception {
        final ContainerResponse response = request("", "GET", VndMediaType.API_V1, null, null);

        assertEquals(200, response.getStatus());
        assertEquals(VndMediaType.API_V1, response.getMediaType().toString());
        assertTrue(response.getEntity() instanceof ApiDescriptorDto);
    }

    @Test
    public void unsupportedAcceptReturnsAProblem406() throws Exception {
        assertProblem(request("", "GET", MediaType.APPLICATION_XML, null, null), 406);
    }

    @Test
    public void unsupportedRequestMediaTypeReturnsAProblem415() throws Exception {
        assertProblem(request("tokens", "POST", MediaType.APPLICATION_JSON,
                MediaType.TEXT_PLAIN, "{}"), 415);
    }

    @Test
    public void tokenCollectionRoutesBasicLoginWithoutARequestBody() throws Exception {
        final String basic = java.util.Base64.getEncoder().encodeToString(
                "patient@example.com:new-password".getBytes(StandardCharsets.UTF_8));
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("tokens"),
                "POST", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        request.header(HttpHeaders.AUTHORIZATION, "Basic " + basic);

        final ContainerResponse response = application.apply(request).get(5, TimeUnit.SECONDS);

        assertEquals(200, response.getStatus());
        assertEquals("access", response.getHeaderString("X-Access-Token"));
        assertEquals("refresh", response.getHeaderString("X-Refresh-Token"));
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    public void tokenCollectionRoutesRefreshByItsMediaType() throws Exception {
        final ContainerResponse response = request("tokens", "POST", MediaType.APPLICATION_JSON,
                VndMediaType.REFRESH_TOKEN_REQUEST_V1, "{\"refreshToken\":\"old-refresh\"}");

        assertEquals(200, response.getStatus());
        assertEquals("new-access", response.getHeaderString("X-Access-Token"));
        assertEquals("new-refresh", response.getHeaderString("X-Refresh-Token"));
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    public void plainJsonWithRefreshTokenDoesNotSwitchTheLoginContract() throws Exception {
        final ContainerResponse response = request("tokens", "POST", MediaType.APPLICATION_JSON,
                MediaType.APPLICATION_JSON, "{\"refreshToken\":\"old-refresh\"}");

        assertEquals(401, response.getStatus());
        assertTrue(response.getHeaderString(HttpHeaders.WWW_AUTHENTICATE).startsWith("Basic "));
    }

    @Test
    public void unknownApiRouteStaysJsonInsteadOfFallingThroughToTheSpa() throws Exception {
        final ContainerResponse response = request("does-not-exist", "GET",
                MediaType.APPLICATION_JSON, null, null);

        assertProblem(response, 404);
        assertEquals("/api/does-not-exist", ((ApiErrorDto) response.getEntity()).getInstance());
    }

    @Test
    public void unsupportedMethodReturnsAProblem405AndAllowHeader() throws Exception {
        final ContainerResponse response = request("", "DELETE", MediaType.APPLICATION_JSON, null, null);

        assertProblem(response, 405);
        assertTrue(response.getAllowedMethods().contains("GET"));
    }

    @Test
    public void passwordResetIntentIsSelectedByVendorContentType() throws Exception {
        final ContainerResponse requestResponse = request(
                "users",
                "PATCH",
                MediaType.APPLICATION_JSON,
                VndMediaType.PASSWORD_RESET_REQUEST_V1,
                "{\"email\":\"patient@example.com\"}");
        final ContainerResponse confirmationResponse = request(
                "users",
                "PATCH",
                MediaType.APPLICATION_JSON,
                VndMediaType.PASSWORD_RESET_CONFIRMATION_V1,
                "{\"token\":\"opaque-token\",\"password\":\"new-password\",\"repeatPassword\":\"new-password\"}");

        assertEquals(202, requestResponse.getStatus());
        assertEquals(200, confirmationResponse.getStatus());
    }

    private ContainerResponse request(final String path,
                                      final String method,
                                      final String accept,
                                      final String contentType,
                                      final String body) throws Exception {
        final ContainerRequest request = new ContainerRequest(
                BASE_URI,
                BASE_URI.resolve(path),
                method,
                null,
                new MapPropertiesDelegate()
        );
        if (accept != null) {
            request.header(HttpHeaders.ACCEPT, accept);
        }
        if (contentType != null) {
            request.header(HttpHeaders.CONTENT_TYPE, contentType);
        }
        if (body != null) {
            request.setEntityStream(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        }
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private void assertProblem(final ContainerResponse response, final int status) {
        assertEquals(status, response.getStatus());
        assertEquals(ApiProblemResponses.PROBLEM_JSON, response.getMediaType().toString());
        assertTrue(response.getEntity() instanceof ApiErrorDto);
        final ApiErrorDto body = (ApiErrorDto) response.getEntity();
        assertEquals(status, body.getStatus());
        assertEquals("about:blank", body.getType());
        assertTrue(body.getDetail() != null && !body.getDetail().isBlank());
    }
}
