package ar.edu.itba.paw.services;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.model.*;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;
import ar.edu.itba.paw.model.exceptions.FileNotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class ExamServiceImplTest {

    private static final UUID ORDER_FOLDER_ID = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
    private static final UUID RESULT_FOLDER_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final String ID_NUMBER = "DNI1234567";
    private static final String FIRST = "Juan";
    private static final String LAST = "Pérez";
    private static final LocalDate DOB = LocalDate.of(1990, 1, 1);
    private static final String EMAIL = "juan@example.com";
    private static final String MOBILE = "+54-11-5555-0000";
    private static final String PWD_HASH = "$2a$10$hashDeEjemplo";
    private static final String LICENSE_NUMBER = "MP123456";
    private static final String SPECIALTY = "Cardiología";
    private static final String EXAM_TYPE = "Electrocardiograma";
    private static final String EXAM_DESCRIPTION = "ECG de rutina";
    private static final LocalDateTime FUTURE_APPOINTMENT = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    private static final String REASON = "Consulta de rutina";

    @InjectMocks
    private ExamServiceImpl examService;
    
    @Mock
    private ExamDao examDaoMock;

    @Mock
    private AppointmentService appointmentServiceMock;
    
    @Mock
    private FileService fileServiceMock;
    
    @Mock
    private PatientDao patientDaoMock;

    @Mock
    private MedicDao medicDaoMock;

    @Mock
    private FileDao fileDaoMock;

    @Mock
    private EmailService emailServiceMock;

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        List<File> orderFiles = List.of();
        
        when(fileServiceMock.createFolder())
                .thenReturn(ORDER_FOLDER_ID)
                .thenReturn(RESULT_FOLDER_ID);
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");

        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Exam createdExam = new Exam();
        createdExam.setPatient(patient);
        createdExam.setMedic(medic);
        createdExam.setType(EXAM_TYPE);
        createdExam.setDescription(EXAM_DESCRIPTION);
        
        when(examDaoMock.create(eq(patientId), eq(medicId), eq(null), 
                               eq(EXAM_DESCRIPTION), eq(EXAM_TYPE), 
                               eq(ORDER_FOLDER_ID), eq(RESULT_FOLDER_ID)))
                .thenReturn(createdExam);
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(patient));
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));

        // 2. Ejercitar la class under class
        Exam exam = examService.create(patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFiles, null);

        // 3. Postcondiciones
        assertNotNull(exam);
        assertEquals(EXAM_TYPE, exam.getType());
        assertEquals(EXAM_DESCRIPTION, exam.getDescription());
    }

    @Test
    public void testCreateWithAppointmentSuccess() {
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        List<File> orderFiles = List.of();

        when(fileServiceMock.createFolder())
                .thenReturn(ORDER_FOLDER_ID)
                .thenReturn(RESULT_FOLDER_ID);

        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");

        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Appointment expectedAppointment = new Appointment();
        UUID appointmentId = UUID.randomUUID();
        expectedAppointment.setId(appointmentId);
        expectedAppointment.setMedic(new Medic(medicId));
        expectedAppointment.setPatient(new Patient(patientId));
        expectedAppointment.setAppointmentAt(FUTURE_APPOINTMENT);
        expectedAppointment.setReason(REASON);

        when(appointmentServiceMock.findById(appointmentId))
                .thenReturn(Optional.of(expectedAppointment));

        Exam createdExam = new Exam();
        createdExam.setPatient(patient);
        createdExam.setMedic(medic);
        createdExam.setType(EXAM_TYPE);
        createdExam.setDescription(EXAM_DESCRIPTION);
        createdExam.setAppointment(expectedAppointment);

        when(examDaoMock.create(eq(patientId), eq(medicId), eq(appointmentId),
                eq(EXAM_DESCRIPTION), eq(EXAM_TYPE), 
                eq(ORDER_FOLDER_ID), eq(RESULT_FOLDER_ID)))
                .thenReturn(createdExam);

        // 2. Ejercitar
        Exam exam = examService.create(
                patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFiles, appointmentId
        );

        // 3. Postcondiciones
        assertNotNull(exam);
        assertEquals(EXAM_TYPE, exam.getType());
        assertEquals(EXAM_DESCRIPTION, exam.getDescription());
        assertNotNull(exam.getAppointment());
        assertEquals(expectedAppointment.getId(), exam.getAppointment().getId());

    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String newDescription = "Updated description";
        String newType = "Updated type";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Exam existingExam = new Exam();
        existingExam.setId(examId);
        existingExam.setPatient(patient);
        existingExam.setMedic(medic);
        existingExam.setType(EXAM_TYPE);
        existingExam.setDescription(EXAM_DESCRIPTION);

        Exam updatedExam = new Exam();
        updatedExam.setId(examId);
        updatedExam.setPatient(patient);
        updatedExam.setMedic(medic);
        updatedExam.setType(newType);
        updatedExam.setDescription(newDescription);

        when(examDaoMock.findById(examId)).thenReturn(Optional.of(existingExam));
        when(examDaoMock.update(eq(examId), eq(newDescription), eq(newType), eq(null))).thenReturn(updatedExam);


        // 2. Ejercitar la class under class
        Exam result = examService.update(examId, newDescription, newType, null);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newDescription, result.getDescription());
        assertEquals(newType, result.getType());


    }

    @Test
    public void testUpdateExamNotFound(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        when(examDaoMock.findById(examId)).thenReturn(Optional.empty());

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            examService.update(examId, "New description", "New type", null);
            fail("Should have thrown ExamNotFoundException");
        } catch (ExamNotFoundException e) {
            assertEquals("Exam not found with id: " + examId.toString(), e.getMessage());
        }

    }


    @Test
    public void testCreateFailureOrderFolderCreation(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        List<File> orderFiles = List.of();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        User medicUser = new User("DNI8765432", "Dr. María", "González",
            LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(patient));
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));

        when(fileServiceMock.createFolder()).thenReturn(null);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.create(patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFiles, null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Failed to create order folder", e.getMessage());
        }
    }

    @Test
    public void testCreateFailureResultFolderCreation(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        List<File> orderFiles = List.of();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        User medicUser = new User("DNI8765432", "Dr. María", "González",
            LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(patient));
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));

        when(fileServiceMock.createFolder())
            .thenReturn(ORDER_FOLDER_ID)
            .thenReturn(null);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.create(patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFiles, null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Failed to create result folder", e.getMessage());
        }
    }

    @Test
    public void testUpdateWithResultResponse(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String newDescription = "Updated description";
        String newType = "Updated type";
        String resultResponse = "Test result response";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Exam existingExam = new Exam();
        existingExam.setId(examId);
        existingExam.setPatient(patient);
        existingExam.setMedic(medic);
        existingExam.setType(EXAM_TYPE);
        existingExam.setDescription(EXAM_DESCRIPTION);

        Exam updatedExam = new Exam();
        updatedExam.setId(examId);
        updatedExam.setPatient(patient);
        updatedExam.setMedic(medic);
        updatedExam.setType(newType);
        updatedExam.setDescription(newDescription);
        updatedExam.setResultResponse(resultResponse);

        when(examDaoMock.findById(examId)).thenReturn(Optional.of(existingExam));
        when(examDaoMock.update(eq(examId), eq(newDescription), eq(newType), eq(resultResponse))).thenReturn(updatedExam);

        // 2. Ejercitar la class under test
        Exam result = examService.update(examId, newDescription, newType, resultResponse);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newDescription, result.getDescription());
        assertEquals(newType, result.getType());
        assertEquals(resultResponse, result.getResultResponse());
    }

    @Test
    public void testAddResultFilesExamNotFound(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        List<File> resultFiles = List.of(new File());
        
        when(examDaoMock.getResultsFolderId(examId)).thenReturn(null);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.addResultFiles(examId, resultFiles);
            fail("Should have thrown ExamNotFoundException");
        } catch (ExamNotFoundException e) {
            assertEquals("Exam not found with id: " + examId.toString(), e.getMessage());
        }
    }
    
    @Test
    public void testRemoveResultFileNotFound(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        UUID fileId = UUID.randomUUID();
        
        when(fileServiceMock.findById(fileId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.removeResultFile(examId, fileId);
            fail("Should have thrown FileNotFoundException");
        } catch (FileNotFoundException e) {
            assertEquals("File not found with id: " + fileId.toString(), e.getMessage());
        }
    }
    
    @Test
    public void testRemoveResultFileWrongExam(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        UUID fileId = UUID.randomUUID();
        UUID fileFolderId = UUID.randomUUID();
        UUID examFolderId = UUID.randomUUID(); // Folder diferente
        
        File file = new File();
        file.setId(fileId);
        file.setFolderId(fileFolderId);
        
        when(fileServiceMock.findById(fileId)).thenReturn(Optional.of(file));
        when(examDaoMock.getResultsFolderId(examId)).thenReturn(examFolderId);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.removeResultFile(examId, fileId);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Trying to remove file from wrong exam: " + examId.toString(), e.getMessage());
        }
    }
    
    @Test
    public void testRemoveResultFileNullFolderId(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        UUID fileId = UUID.randomUUID();
        
        File file = new File();
        file.setId(fileId);
        file.setFolderId(null); // Sin folder asociado
        
        when(fileServiceMock.findById(fileId)).thenReturn(Optional.of(file));
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            examService.removeResultFile(examId, fileId);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Folder id not found with file id: " + fileId.toString(), e.getMessage());
        }
    }

    @Test
    public void testIsOwnedByPatientUsernameSuccess(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String username = "patient@example.com";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        user.setEmail(username);
        
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        
        Exam exam = new Exam();
        exam.setId(examId);
        exam.setPatient(patient);
        exam.setMedic(medic);
        
        when(examDaoMock.findById(examId)).thenReturn(Optional.of(exam));

        // 2. Ejercitar la class under test
        boolean isOwned = examService.isOwnedByPatientUsername(examId, username);

        // 3. Postcondiciones
        assertTrue(isOwned);
        verify(examDaoMock).findById(examId);
    }

    @Test
    public void testIsOwnedByPatientUsernameInvalid(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String username = "patient@example.com";
        String wrongUsername = "wrong@example.com";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        user.setEmail(username);
        
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        
        Exam exam = new Exam();
        exam.setId(examId);
        exam.setPatient(patient);
        exam.setMedic(medic);
        
        when(examDaoMock.findById(examId)).thenReturn(Optional.of(exam));

        // 2. Ejercitar la class under test
        boolean isOwned = examService.isOwnedByPatientUsername(examId, wrongUsername);

        // 3. Postcondiciones
        assertFalse(isOwned);
        verify(examDaoMock).findById(examId);
    }

    @Test
    public void testIsOwnedByMedicUsernameSuccess(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String username = "medic@example.com";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), username, "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        
        Exam exam = new Exam();
        exam.setId(examId);
        exam.setPatient(patient);
        exam.setMedic(medic);
        
        when(examDaoMock.findById(examId)).thenReturn(Optional.of(exam));

        // 2. Ejercitar la class under test
        boolean isOwned = examService.isOwnedByMedicUsername(examId, username);

        // 3. Postcondiciones
        assertTrue(isOwned);
        verify(examDaoMock).findById(examId);
    }

    @Test
    public void testIsOwnedByMedicUsernameInvalid(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String username = "medic@example.com";
        String wrongUsername = "wrong@example.com";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), username, "+54-11-5555-0001", PWD_HASH, "es");
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);
        
        Exam exam = new Exam();
        exam.setId(examId);
        exam.setPatient(patient);
        exam.setMedic(medic);
        
        when(examDaoMock.findById(examId)).thenReturn(Optional.of(exam));

        // 2. Ejercitar la class under test
        boolean isOwned = examService.isOwnedByMedicUsername(examId, wrongUsername);

        // 3. Postcondiciones
        assertFalse(isOwned);
        verify(examDaoMock).findById(examId);
    }

}
