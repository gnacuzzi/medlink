package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentEmail;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CancelAppointmentCommand;
import ar.edu.itba.paw.interfaces.CreateAppointmentCommand;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.TimeSlotDto;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.AppointmentConflictException;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidAppointmentTimeException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AppointmentServiceImplTest {

    // Test constants
    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final UUID PATIENT_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();
    private static final String REASON = "Consulta de rutina";
    private static final LocalDateTime FUTURE_APPOINTMENT = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    private static final LocalDateTime PAST_APPOINTMENT = LocalDateTime.now().minusHours(1);
    private static final LocalDate APPOINTMENT_DATE = LocalDate.now().plusDays(1);

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    @Mock
    private AppointmentDao appointmentDaoMock;
    
    @Mock
    private ScheduleService scheduleServiceMock;

    @Mock
    private MedicService medicServiceMock;

    @Mock
    private EmailService emailServiceMock;

    @Test
    public void testCreateFromCommandSuccess() {
        // 1. Precondiciones
        Map<UUID, Appointment> appointments = storeCreatedAppointments();
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, FUTURE_APPOINTMENT, null)).thenReturn(false);
        CreateAppointmentCommand command = new CreateAppointmentCommand(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, "  " + REASON + "  ");
        AuthenticatedActor actor = new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);

        // 2. Ejercitar la clase bajo prueba
        Appointment result = appointmentService.create(command, actor);

        // 3. Postcondiciones
        assertCreatedAppointment(appointments, result);
    }

    @Test
    public void testCreateFromCommandRejectsDifferentPatient() {
        // 1. Precondiciones
        Map<UUID, Appointment> appointments = storeCreatedAppointments();
        lenient().when(scheduleServiceMock.isMedicAvailable(
                MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime())).thenReturn(true);
        CreateAppointmentCommand command = new CreateAppointmentCommand(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
        AuthenticatedActor actor = new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT);

        // 2. Ejercitar la clase bajo prueba
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class,
                () -> appointmentService.create(command, actor));

        // 3. Postcondiciones
        assertEquals("Forbidden operation", exception.getMessage());
        assertTrue(appointments.isEmpty());
    }

    @Test
    public void testCancelAppointmentSuccess() {
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Map<UUID, Appointment> appointments = storeFutureAppointment(appointmentId);
        CancelAppointmentCommand command = new CancelAppointmentCommand(
                appointmentId, CancelAppointmentCommand.Transition.CANCELLED);
        AuthenticatedActor actor = new AuthenticatedActor(MEDIC_ID, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la clase bajo prueba
        appointmentService.cancel(command, actor, revision -> true);

        // 3. Postcondiciones
        assertFalse(appointments.containsKey(appointmentId));
    }

    @Test
    public void testCancelAppointmentRejectsDifferentMedic() {
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Map<UUID, Appointment> appointments = storeFutureAppointment(appointmentId);
        CancelAppointmentCommand command = new CancelAppointmentCommand(
                appointmentId, CancelAppointmentCommand.Transition.CANCELLED);
        AuthenticatedActor actor = new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la clase bajo prueba
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class,
                () -> appointmentService.cancel(command, actor, revision -> true));

        // 3. Postcondiciones
        assertEquals("Forbidden operation", exception.getMessage());
        assertTrue(appointments.containsKey(appointmentId));
    }

    private Map<UUID, Appointment> storeFutureAppointment(UUID appointmentId) {
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setMedic(new Medic(MEDIC_ID));
        appointment.setPatient(new Patient(PATIENT_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);

        Map<UUID, Appointment> appointments = new HashMap<>();
        appointments.put(appointmentId, appointment);
        when(appointmentDaoMock.findByIdForUpdate(any(UUID.class)))
                .thenAnswer(invocation -> Optional.ofNullable(appointments.get(invocation.getArgument(0))));
        // The rejected cancellation leaves the store unchanged, so this stub can go unused.
        lenient().doAnswer(invocation -> {
            appointments.remove(invocation.getArgument(0));
            return null;
        }).when(appointmentDaoMock).delete(any(UUID.class));
        return appointments;
    }

    @Test
    public void testGetAvailabilityForRangeExcludesBookedSlotOnItsDate() {
        // 1. Precondiciones
        LocalDate start = LocalDate.now().plusDays(2);
        LocalDate next = start.plusDays(1);
        LocalTime opening = LocalTime.of(9, 0);
        LocalTime closing = LocalTime.of(10, 0);
        LocalTime duration = LocalTime.of(0, 30);
        Schedule firstSchedule = new Schedule(MEDIC_ID, start.getDayOfWeek(), opening, closing);
        Schedule nextSchedule = new Schedule(MEDIC_ID, next.getDayOfWeek(), opening, closing);
        Appointment booked = new Appointment(new Medic(MEDIC_ID), new Patient(UUID.randomUUID()),
                start.atTime(opening), REASON);
        booked.setDuration(duration);
        when(scheduleServiceMock.getMedicSchedules(MEDIC_ID)).thenReturn(List.of(firstSchedule, nextSchedule));
        when(appointmentDaoMock.findInRange(eq(MEDIC_ID), isNull(), any(), any(), eq(false))).thenReturn(List.of(booked));
        when(appointmentDaoMock.findInRange(isNull(), eq(PATIENT_ID), any(), any(), eq(false))).thenReturn(List.of());
        when(medicServiceMock.getAppointmentDuration(MEDIC_ID)).thenReturn(duration);
        AuthenticatedActor actor = new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);

        // 2. Ejercitar la clase bajo prueba
        List<AppointmentAvailabilityDay> result = appointmentService.getAvailability(MEDIC_ID, PATIENT_ID, start, 2, actor);

        // 3. Postcondiciones
        assertEquals(2, result.size());
        AppointmentAvailabilityDay firstDay = result.get(0);
        assertEquals(start, firstDay.getDate());
        assertEquals(1, firstDay.getSlots().size());
        assertSlot(firstDay.getSlots().get(0), start.atTime(9, 30), start.atTime(10, 0));

        AppointmentAvailabilityDay secondDay = result.get(1);
        assertEquals(next, secondDay.getDate());
        assertEquals(2, secondDay.getSlots().size());
        assertSlot(secondDay.getSlots().get(0), next.atTime(9, 0), next.atTime(9, 30));
        assertSlot(secondDay.getSlots().get(1), next.atTime(9, 30), next.atTime(10, 0));
    }

    private static void assertSlot(TimeSlotDto slot, LocalDateTime expectedStart, LocalDateTime expectedEnd) {
        assertEquals(expectedStart, slot.getStartTime());
        assertEquals(expectedEnd, slot.getEndTime());
    }

    @Test
    public void testGetAvailabilityRejectsMoreThanThirtyDays() {
        // 1. Precondiciones
        AuthenticatedActor actor = new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);

        // 2. Ejercitar la clase bajo prueba
        InvalidParameterException exception = assertThrows(InvalidParameterException.class,
                () -> appointmentService.getAvailability(MEDIC_ID, PATIENT_ID, APPOINTMENT_DATE, 31, actor));

        // 3. Postcondiciones
        assertEquals("Medic, patient, start date and between 1 and 30 days are required", exception.getMessage());
    }
    
    @Test
    public void testCreateAppointmentSuccess(){
        // 1. Precondiciones
        Map<UUID, Appointment> appointments = storeCreatedAppointments();
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, FUTURE_APPOINTMENT, null))
                .thenReturn(false);
        
        // 2. Ejercitar la class under test
        Appointment result = appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
        
        // 3. Postcondiciones
        assertCreatedAppointment(appointments, result);
    }

    @Test
    public void appointmentNotificationsUseSavedDetailsAndOnlySendAfterCommit() {
        final User patientUser = new User();
        patientUser.setEmail("patient@example.test");
        patientUser.setFirstName("Patient");
        patientUser.setLocale("es");
        final Patient patient = new Patient(PATIENT_ID);
        patient.setUser(patientUser);
        final User medicUser = new User();
        medicUser.setEmail("medic@example.test");
        medicUser.setFirstName("Medic");
        medicUser.setLocale("en");
        final Medic medic = new Medic(MEDIC_ID);
        medic.setUser(medicUser);
        final Appointment saved = new Appointment(medic, patient, FUTURE_APPOINTMENT, REASON);
        saved.setId(UUID.randomUUID());
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(),
                FUTURE_APPOINTMENT.toLocalTime())).thenReturn(true);
        when(appointmentDaoMock.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON)).thenReturn(saved);

        final List<AppointmentEmail> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(1));
            return null;
        }).when(emailServiceMock).sendAppointmentCreatedEmail(eq("patient@example.test"), any(AppointmentEmail.class), eq("es"));
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(1));
            return null;
        }).when(emailServiceMock).sendAppointmentCreatedEmailToMedic(eq("medic@example.test"), any(AppointmentEmail.class), eq("en"));

        final TransactionTemplate transaction = new TransactionTemplate(new AbstractPlatformTransactionManager() {
            @Override protected Object doGetTransaction() { return new Object(); }
            @Override protected void doBegin(Object transaction, TransactionDefinition definition) { }
            @Override protected void doCommit(DefaultTransactionStatus status) { }
            @Override protected void doRollback(DefaultTransactionStatus status) { }
        });
        transaction.executeWithoutResult(status -> {
            appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
            assertTrue(sent.isEmpty());
            status.setRollbackOnly();
        });
        assertTrue(sent.isEmpty());

        final AppointmentEmail expected = AppointmentEmail.from(saved);
        transaction.executeWithoutResult(status -> {
            appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
            assertTrue(sent.isEmpty());
            medicUser.setFirstName("Edited after booking");
        });
        assertEquals(List.of(expected, expected), sent);
    }

    private Map<UUID, Appointment> storeCreatedAppointments() {
        Map<UUID, Appointment> appointments = new HashMap<>();
        // A rejected request leaves the store empty, so this stub can go unused.
        lenient().when(appointmentDaoMock.create(any(UUID.class), any(UUID.class), any(LocalDateTime.class), anyString()))
                .thenAnswer(invocation -> {
                    Appointment appointment = new Appointment();
                    appointment.setId(UUID.randomUUID());
                    appointment.setMedic(new Medic(invocation.<UUID>getArgument(0)));
                    appointment.setPatient(new Patient(invocation.<UUID>getArgument(1)));
                    appointment.setAppointmentAt(invocation.getArgument(2));
                    appointment.setReason(invocation.getArgument(3));
                    appointments.put(appointment.getId(), appointment);
                    return appointment;
                });
        return appointments;
    }

    private static void assertCreatedAppointment(Map<UUID, Appointment> appointments, Appointment result) {
        assertNotNull(result);
        assertEquals(1, appointments.size());
        Appointment stored = appointments.get(result.getId());
        assertNotNull(stored);
        assertAppointmentDetails(stored);
        assertAppointmentDetails(result);
    }

    private static void assertAppointmentDetails(Appointment appointment) {
        assertEquals(MEDIC_ID, appointment.getMedic().getId());
        assertEquals(PATIENT_ID, appointment.getPatient().getId());
        assertEquals(FUTURE_APPOINTMENT, appointment.getAppointmentAt());
        assertEquals(REASON, appointment.getReason());
    }
    
    @Test
    public void testCreateAppointmentNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.create(null, PATIENT_ID, FUTURE_APPOINTMENT, REASON));
        assertEquals("Medic and medic ID cannot be null", ex.getMessage());
    }
    
    @Test
    public void testCreateAppointmentPastDate(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidAppointmentTimeException ex = assertThrows(InvalidAppointmentTimeException.class,
                () -> appointmentService.create(MEDIC_ID, PATIENT_ID, PAST_APPOINTMENT, REASON));
        assertEquals("Cannot schedule appointments in the past", ex.getMessage());
    }
    
    @Test
    public void testCreateAppointmentMedicNotAvailable(){
        // 1. Precondiciones
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(false);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidAppointmentTimeException ex = assertThrows(InvalidAppointmentTimeException.class,
                () -> appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON));
        assertEquals("Medic is not available at the requested time according to their schedule", ex.getMessage());
    }
    
    @Test
    public void testCreateAppointmentConflict(){
        // 1. Precondiciones
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, FUTURE_APPOINTMENT, null))
                .thenReturn(true);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        AppointmentConflictException ex = assertThrows(AppointmentConflictException.class,
                () -> appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON));
        assertEquals("Medic already has an appointment at this time", ex.getMessage());
    }
    
    @Test
    public void testCreateAppointmentEmptyReason(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, ""));
        assertEquals("Appointment reason cannot be null or empty", ex.getMessage());
    }

    @Test
    public void testGetTimeSlotsAvailableByDateNoSchedule(){
        // 1. Precondiciones - Médico sin horarios
        when(scheduleServiceMock.getMedicSchedulesForDay(MEDIC_ID, APPOINTMENT_DATE.getDayOfWeek()))
                .thenReturn(List.of());
        
        // 2. Ejercitar la class under test
        List<TimeSlotDto> result = appointmentService.getTimeSlotsAvailableByDate(MEDIC_ID, PATIENT_ID, APPOINTMENT_DATE);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
    
    @Test
    public void testGetTimeSlotsAvailableByDateNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.getTimeSlotsAvailableByDate(null, PATIENT_ID, APPOINTMENT_DATE));
        assertEquals("Medic ID cannot be null", ex.getMessage());
    }
    
    @Test
    public void testGetTimeSlotsAvailableByDateNullPatientId(){
        // 1. Precondiciones - patientId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.getTimeSlotsAvailableByDate(MEDIC_ID, null, APPOINTMENT_DATE));
        assertEquals("Patient ID cannot be null", ex.getMessage());
    }
    
    @Test
    public void testGetTimeSlotsAvailableByDateNullDate(){
        // 1. Precondiciones - date es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.getTimeSlotsAvailableByDate(MEDIC_ID, PATIENT_ID, null));
        assertEquals("Date cannot be null", ex.getMessage());
    }

    @Test
    public void testCanCancelByPatientUsernameTrue(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPatient(new Patient(PATIENT_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);

        when(appointmentDaoMock.isOwnedByPatientUsername(appointmentId, "patient@example.com")).thenReturn(true);
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // 2. Ejecitar
        boolean result = appointmentService.canCancelByPatientUsername(appointmentId, "patient@example.com");

        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testCanCancelByPatientUsernameFalse(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPatient(new Patient(PATIENT_ID));
        appointment.setAppointmentAt(PAST_APPOINTMENT);

        when(appointmentDaoMock.isOwnedByPatientUsername(appointmentId, "patient@example.com")).thenReturn(true);
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // 2. Ejecución
        boolean result = appointmentService.canCancelByPatientUsername(appointmentId, "patient@example.com");

        // 3. Postcondiciones
        assertFalse(result);
    }

    @Test
    public void testCanCancelByMedicUsernameTrue(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setMedic(new Medic(MEDIC_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);

        when(appointmentDaoMock.isOwnedByMedicUsername(appointmentId, "medic@example.com")).thenReturn(true);
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // 2. Ejecución
        boolean result = appointmentService.canCancelByMedicUsername(appointmentId, "medic@example.com");

        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testCanCancelByMedicUsernameFalse(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setMedic(new Medic(MEDIC_ID));
        appointment.setAppointmentAt(PAST_APPOINTMENT);

        when(appointmentDaoMock.isOwnedByMedicUsername(appointmentId, "medic@example.com")).thenReturn(true);
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // 2. Ejecución
        boolean result = appointmentService.canCancelByMedicUsername(appointmentId, "medic@example.com");

        // 3. Postcondiciones
        assertFalse(result);
    }


}
