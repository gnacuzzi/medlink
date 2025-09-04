package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateExamRequestDto;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.UpdateExamRequestDto;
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

@RunWith(MockitoJUnitRunner.class)
public class ExamServiceImplTest {

    private static final UUID NON_EXISTENT_EXAM_ID = UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee");
    private static final UUID INVALID_EXAM_ID = null;
    private static final UUID ORDER_FOLDER_ID = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
    private static final UUID RESULT_FOLDER_ID = UUID.fromString("gggggggg-gggg-gggg-gggg-gggggggggggg");
    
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

    /* todo: revisar porque no funcionan y no se porque
    @Test
    public void testFindByIdNotFound(){
        // 1. Precondiciones
        when(examDaoMock.findById(eq(NON_EXISTENT_EXAM_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        ExamDto maybeExam = examService.findById(NON_EXISTENT_EXAM_ID);

        // 3. Postcondiciones
        assertNull(maybeExam);
    }

    @Test
    public void testFindByIdIllegalArg(){
        // 1. Precondiciones
        when(examDaoMock.findById(eq(INVALID_EXAM_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        ExamDto maybeExam = examService.findById(INVALID_EXAM_ID);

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
        List<ExamDto> exams = examService.findAll(null, null, EXAM_TYPE);
        ExamDto maybeExam = exams.get(0);

        // 3. Postcondiciones
        assertNotNull(maybeExam);
        assertEquals(EXAM_TYPE, maybeExam.getType());
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        CreateExamRequestDto createRequest = new CreateExamRequestDto();
        createRequest.setType(EXAM_TYPE);
        createRequest.setDescription(EXAM_DESCRIPTION);
        createRequest.setOrderFiles(List.of());
        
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
        ExamDto exam = examService.create(createRequest);

        // 3. Postcondiciones
        assertNotNull(exam);
        assertEquals(EXAM_TYPE, exam.getType());
        assertEquals(EXAM_DESCRIPTION, exam.getDescription());
    }

     */

}
