package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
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
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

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
    private static final DayOfWeek MONDAY = DayOfWeek.MONDAY;
    private static final LocalTime MORNING_TIME = LocalTime.of(10, 0);
    private static final LocalTime APPOINTMENT_DURATION = LocalTime.of(0, 30); // 30 minutos

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    @Mock
    private AppointmentDao appointmentDaoMock;
    
    @Mock
    private ScheduleService scheduleServiceMock;
    
    @Mock
    private MedicService medicServiceMock;

    @Test
    public void testCreateAppointmentSuccess(){
        // 1. Precondiciones
        Appointment expectedAppointment = new Appointment();
        expectedAppointment.setId(UUID.randomUUID());
        expectedAppointment.setMedic(new Medic(MEDIC_ID));
        expectedAppointment.setPatient(new Patient(PATIENT_ID));
        expectedAppointment.setAppointmentAt(FUTURE_APPOINTMENT);
        expectedAppointment.setReason(REASON);
        
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, FUTURE_APPOINTMENT, null))
                .thenReturn(false);
        when(appointmentDaoMock.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON))
                .thenReturn(expectedAppointment);
        
        // 2. Ejercitar la class under test
        Appointment result = appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(MEDIC_ID, result.getMedic().getId());
        assertEquals(PATIENT_ID, result.getPatient().getId());
        assertEquals(FUTURE_APPOINTMENT, result.getAppointmentAt());
        assertEquals(REASON, result.getReason());
    }
    
    @Test
    public void testCreateAppointmentNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.create(null, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Medic and medic ID cannot be null", e.getMessage());
        }
    }
    
    @Test
    public void testCreateAppointmentPastDate(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.create(MEDIC_ID, PATIENT_ID, PAST_APPOINTMENT, REASON);
            fail("Should have thrown InvalidAppointmentTimeException");
        } catch (InvalidAppointmentTimeException e) {
            assertEquals("Cannot schedule appointments in the past", e.getMessage());
        }
    }
    
    @Test
    public void testCreateAppointmentMedicNotAvailable(){
        // 1. Precondiciones
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(false);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
            fail("Should have thrown InvalidAppointmentTimeException");
        } catch (InvalidAppointmentTimeException e) {
            assertEquals("Medic is not available at the requested time according to their schedule", e.getMessage());
        }
    }
    
    @Test
    public void testCreateAppointmentConflict(){
        // 1. Precondiciones
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, FUTURE_APPOINTMENT.getDayOfWeek(), FUTURE_APPOINTMENT.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, FUTURE_APPOINTMENT, null))
                .thenReturn(true);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, REASON);
            fail("Should have thrown AppointmentConflictException");
        } catch (AppointmentConflictException e) {
            assertEquals("Medic already has an appointment at this time", e.getMessage());
        }
    }
    
    @Test
    public void testCreateAppointmentEmptyReason(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.create(MEDIC_ID, PATIENT_ID, FUTURE_APPOINTMENT, "");
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Appointment reason cannot be null or empty", e.getMessage());
        }
    }

    @Test
    public void testUpdateAppointmentSuccess(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        LocalDateTime newAppointmentTime = FUTURE_APPOINTMENT.plusHours(1);
        
        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(appointmentId);
        existingAppointment.setMedic(new Medic(MEDIC_ID));
        existingAppointment.setPatient(new Patient(PATIENT_ID));
        existingAppointment.setAppointmentAt(FUTURE_APPOINTMENT);
        existingAppointment.setReason(REASON);
        
        Appointment updatedAppointment = new Appointment();
        updatedAppointment.setId(appointmentId);
        updatedAppointment.setMedic(new Medic(MEDIC_ID));
        updatedAppointment.setPatient(new Patient(PATIENT_ID));
        updatedAppointment.setAppointmentAt(newAppointmentTime);
        updatedAppointment.setReason("Updated reason");
        
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(existingAppointment));
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, newAppointmentTime.getDayOfWeek(), newAppointmentTime.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, newAppointmentTime, appointmentId))
                .thenReturn(false);
        when(appointmentDaoMock.update(org.mockito.ArgumentMatchers.any(Appointment.class)))
                .thenReturn(updatedAppointment);
        
        // 2. Ejercitar la class under test
        Appointment result = appointmentService.update(updatedAppointment);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(appointmentId, result.getId());
        assertEquals(newAppointmentTime, result.getAppointmentAt());
        assertEquals("Updated reason", result.getReason());
    }
    
    @Test
    public void testUpdateAppointmentNotFound(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setMedic(new Medic(MEDIC_ID));
        appointment.setPatient(new Patient(PATIENT_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);
        appointment.setReason(REASON);
        
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.update(appointment);
            fail("Should have thrown AppointmentNotFoundException");
        } catch (AppointmentNotFoundException e) {
            assertEquals("Appointment with ID " + appointmentId + " does not exist", e.getMessage());
        }
    }
    
    @Test
    public void testUpdateAppointmentNullAppointment(){
        // 1. Precondiciones - appointment es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.update(null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Appointment and appointment ID cannot be null", e.getMessage());
        }
    }

    @Test
    public void testGetMedicAppointmentsByDateSuccess(){
        // 1. Precondiciones
        Appointment appointment1 = new Appointment();
        appointment1.setId(UUID.randomUUID());
        appointment1.setMedic(new Medic(MEDIC_ID));
        appointment1.setAppointmentAt(APPOINTMENT_DATE.atTime(10, 0));
        
        Appointment appointment2 = new Appointment();
        appointment2.setId(UUID.randomUUID());
        appointment2.setMedic(new Medic(MEDIC_ID));
        appointment2.setAppointmentAt(APPOINTMENT_DATE.atTime(15, 0));
        
        List<Appointment> expectedAppointments = List.of(appointment1, appointment2);
        
        PaginatedResult<Appointment> paginatedResult = new PaginatedResult<>(expectedAppointments, 1, 1000, 2, 1);
        
        when(appointmentDaoMock.findAll(
                org.mockito.ArgumentMatchers.eq(MEDIC_ID),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any(LocalDateTime.class),
                org.mockito.ArgumentMatchers.any(LocalDateTime.class),
                org.mockito.ArgumentMatchers.eq(false),
                org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq(1000)
        )).thenReturn(paginatedResult);
        
        // 2. Ejercitar la class under test
        List<Appointment> result = appointmentService.getMedicAppointmentsByDate(MEDIC_ID, APPOINTMENT_DATE);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(appointment1.getId(), result.get(0).getId());
        assertEquals(appointment2.getId(), result.get(1).getId());
    }
    
    @Test
    public void testGetMedicAppointmentsByDateNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.getMedicAppointmentsByDate(null, APPOINTMENT_DATE);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Medic ID cannot be null", e.getMessage());
        }
    }
    
    @Test
    public void testGetMedicAppointmentsByDateNullDate(){
        // 1. Precondiciones - date es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.getMedicAppointmentsByDate(MEDIC_ID, null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Date cannot be null", e.getMessage());
        }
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
        try {
            appointmentService.getTimeSlotsAvailableByDate(null, PATIENT_ID, APPOINTMENT_DATE);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Medic ID cannot be null", e.getMessage());
        }
    }
    
    @Test
    public void testGetTimeSlotsAvailableByDateNullPatientId(){
        // 1. Precondiciones - patientId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.getTimeSlotsAvailableByDate(MEDIC_ID, null, APPOINTMENT_DATE);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Patient ID cannot be null", e.getMessage());
        }
    }
    
    @Test
    public void testGetTimeSlotsAvailableByDateNullDate(){
        // 1. Precondiciones - date es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            appointmentService.getTimeSlotsAvailableByDate(MEDIC_ID, PATIENT_ID, null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Date cannot be null", e.getMessage());
        }
    }

    @Test
    public void testCanUserCancelAppointmentSuccess(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPatient(new Patient(USER_ID));
        appointment.setMedic(new Medic(MEDIC_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);
        
        when(appointmentDaoMock.findById(appointmentId))
                .thenReturn(Optional.of(appointment));
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.canUserCancelAppointment(appointmentId, USER_ID, true);
        
        // 3. Postcondiciones
        assertTrue(result);
    }
    
    @Test
    public void testCanUserCancelAppointmentNullAppointmentId(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.canUserCancelAppointment(null, USER_ID, true);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testCanUserAccessAppointmentSuccess(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPatient(new Patient(PATIENT_ID));
        appointment.setMedic(new Medic(USER_ID));
        appointment.setAppointmentAt(FUTURE_APPOINTMENT);
        
        when(appointmentDaoMock.findById(appointmentId))
                .thenReturn(Optional.of(appointment));
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.canUserAccessAppointment(appointmentId, USER_ID, false);
        
        // 3. Postcondiciones
        assertTrue(result);
    }
    
    @Test
    public void testCanUserAccessAppointmentNullUserId(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.canUserAccessAppointment(appointmentId, null, true);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testIsAppointmentInPastSuccess(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setAppointmentAt(PAST_APPOINTMENT);
        
        when(appointmentDaoMock.findById(appointmentId))
                .thenReturn(Optional.of(appointment));
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.isAppointmentInPast(appointmentId);
        
        // 3. Postcondiciones
        assertTrue(result);
    }
    
    @Test
    public void testIsAppointmentInPastNullAppointmentId(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = appointmentService.isAppointmentInPast(null);
        
        // 3. Postcondiciones
        assertFalse(result);
    }

}
