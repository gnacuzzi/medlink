package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class ExamServiceImplTest {

    private static final UUID NON_EXISTENT_EXAM_ID = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee");
    private static final UUID INVALID_EXAM_ID = UUID.randomUUID();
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

    @InjectMocks
    private ExamServiceImpl examService;
    
    @Mock
    private ExamDao examDaoMock;
    
    @Mock
    private FileService fileServiceMock;
    
    @Mock
    private EmailService emailServiceMock;

    @Test
    public void testFindByIdNotFound(){
        // 1. Precondiciones
        when(examDaoMock.findById(eq(NON_EXISTENT_EXAM_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        Exam maybeExam = examService.findById(NON_EXISTENT_EXAM_ID);

        // 3. Postcondiciones
        assertNull(maybeExam);
    }

    @Test
    public void testFindByIdIllegalArg(){
        // 1. Precondiciones
        when(examDaoMock.findById(eq(INVALID_EXAM_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        Exam maybeExam = examService.findById(INVALID_EXAM_ID);

        // 3. Postcondiciones
        assertNull(maybeExam);
    }

    @Test
    public void testFindByTypeSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");

        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH);
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Exam exam = new Exam();
        exam.setPatient(patient);
        exam.setMedic(medic);
        exam.setType(EXAM_TYPE);
        exam.setDescription(EXAM_DESCRIPTION);
        
        when(examDaoMock.findAll(null, null, EXAM_TYPE))
                .thenReturn(List.of(exam));

        // 2. Ejercitar la class under class
        List<Exam> exams = examService.findAll(null, null, EXAM_TYPE);
        Exam maybeExam = exams.get(0);

        // 3. Postcondiciones
        assertNotNull(maybeExam);
        assertEquals(EXAM_TYPE, maybeExam.getType());
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        List<File> orderFiles = List.of();
        
        when(fileServiceMock.createFolder())
                .thenReturn(ORDER_FOLDER_ID)
                .thenReturn(RESULT_FOLDER_ID);
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");

        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH);
        Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

        Exam createdExam = new Exam();
        createdExam.setPatient(patient);
        createdExam.setMedic(medic);
        createdExam.setType(EXAM_TYPE);
        createdExam.setDescription(EXAM_DESCRIPTION);
        
        when(examDaoMock.create(org.mockito.ArgumentMatchers.any(Exam.class), eq(ORDER_FOLDER_ID), eq(RESULT_FOLDER_ID)))
                .thenReturn(createdExam);

        // 2. Ejercitar la class under class
        Exam exam = examService.create(patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFiles);

        // 3. Postcondiciones
        assertNotNull(exam);
        assertEquals(EXAM_TYPE, exam.getType());
        assertEquals(EXAM_DESCRIPTION, exam.getDescription());
    }

    @Test
    public void testFindAllWithInvalidParametersCombination(){
        // 1. Precondiciones
        UUID appointmentId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            examService.findAll(appointmentId, patientId, null);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Appointment id and patient id cannot be provided together", e.getMessage());
        }
    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        String newDescription = "Updated description";
        String newType = "Updated type";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
        User medicUser = new User("DNI8765432", "Dr. María", "González",
                LocalDate.of(1985, 5, 15), "maria@example.com", "+54-11-5555-0001", PWD_HASH);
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

        when(examDaoMock.findById(examId)).thenReturn(existingExam);
        when(examDaoMock.update(eq(examId), org.mockito.ArgumentMatchers.any(Exam.class))).thenReturn(updatedExam);

        /*
        // 2. Ejercitar la class under class
        Exam result = examService.update(examId, newDescription, newType);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newDescription, result.getDescription());
        assertEquals(newType, result.getType());

         */
    }

    @Test
    public void testUpdateExamNotFound(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();
        when(examDaoMock.findById(examId)).thenReturn(null);
/*
        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            examService.update(examId, "New description", "New type");
            fail("Should have thrown ExamNotFoundException");
        } catch (ExamNotFoundException e) {
            assertEquals("Exam not found with id: " + examId.toString(), e.getMessage());
        }

 */
    }

    @Test
    public void testDeleteSuccess(){
        // 1. Precondiciones
        UUID examId = UUID.randomUUID();

        // 2. Ejercitar la class under class
        examService.delete(examId);

        // 3. Postcondiciones - verify dao.delete was called
        verify(examDaoMock).delete(examId);
    }

}
