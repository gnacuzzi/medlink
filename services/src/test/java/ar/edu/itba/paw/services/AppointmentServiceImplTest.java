package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.TimeSlotDto;
import ar.edu.itba.paw.model.exceptions.AppointmentConflictException;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidAppointmentTimeException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    @Mock
    private AppointmentDao appointmentDaoMock;
    
    @Mock
    private ScheduleService scheduleServiceMock;
    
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
    public void testUpdateAppointmentSuccess(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        LocalDateTime newAppointmentTime = FUTURE_APPOINTMENT.plusHours(1);
        String updatedReason = "Updated reason";
        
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
        updatedAppointment.setReason(updatedReason);
        
        Appointment returnedAppointment = new Appointment();
        returnedAppointment.setId(appointmentId);
        returnedAppointment.setMedic(new Medic(MEDIC_ID));
        returnedAppointment.setPatient(new Patient(PATIENT_ID));
        returnedAppointment.setAppointmentAt(newAppointmentTime);
        returnedAppointment.setReason(updatedReason);
        
        when(appointmentDaoMock.findById(appointmentId)).thenReturn(Optional.of(existingAppointment));
        when(scheduleServiceMock.isMedicAvailable(MEDIC_ID, newAppointmentTime.getDayOfWeek(), newAppointmentTime.toLocalTime()))
                .thenReturn(true);
        when(appointmentDaoMock.hasConflictingAppointment(MEDIC_ID, newAppointmentTime, appointmentId))
                .thenReturn(false);
        when(appointmentDaoMock.update(
                org.mockito.ArgumentMatchers.eq(appointmentId),
                org.mockito.ArgumentMatchers.eq(MEDIC_ID),
                org.mockito.ArgumentMatchers.eq(PATIENT_ID),
                org.mockito.ArgumentMatchers.eq(newAppointmentTime),
                org.mockito.ArgumentMatchers.eq(updatedReason)))
                .thenReturn(returnedAppointment);
        
        // 2. Ejercitar la class under test
        Appointment result = appointmentService.update(updatedAppointment);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(appointmentId, result.getId());
        assertEquals(newAppointmentTime, result.getAppointmentAt());
        assertEquals(updatedReason, result.getReason());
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
        AppointmentNotFoundException ex = assertThrows(AppointmentNotFoundException.class,
                () -> appointmentService.update(appointment));
        assertEquals("Appointment with ID " + appointmentId + " does not exist", ex.getMessage());
    }
    
    @Test
    public void testUpdateAppointmentNullAppointment(){
        // 1. Precondiciones - appointment es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException ex = assertThrows(InvalidParameterException.class,
                () -> appointmentService.update(null));
        assertEquals("Appointment and appointment ID cannot be null", ex.getMessage());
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
