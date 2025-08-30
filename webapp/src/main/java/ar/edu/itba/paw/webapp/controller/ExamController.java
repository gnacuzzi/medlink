package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.dto.PatientDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;
    private final PatientService patientService;

    @Autowired
    public ExamController(final ExamService examService, 
                         final PatientService patientService) {
        this.examService = examService;
        this.patientService = patientService;
    }

    // GET /exams?patientId=uuid - Get exams by patient ID
    @GetMapping({ "", "/" })
    public ModelAndView getExams(@RequestParam(value = "patientId", required = true) final UUID patientId) {
        final ModelAndView mav = new ModelAndView("exams");
        
        try {
            // Find patient
            final PatientDto patientDto = patientService.findById(patientId);
            if (patientDto == null) {
                mav.addObject("error", "Patient not found with id: " + patientId);
                mav.addObject("exams", List.of());
                return mav;
            }
            
            // Get exams by patient ID using the new service method
            final List<Exam> exams = examService.findByPatientId(patientId);
            
            mav.addObject("exams", exams);
            mav.addObject("patient", patientDto);
            mav.addObject("patientId", patientId);
            
        } catch (Exception e) {
            mav.addObject("error", "Error retrieving exams: " + e.getMessage());
            mav.addObject("exams", List.of());
        }
        
        return mav;
    }
    
    // GET /exams/{id} - Get specific exam by ID
    @GetMapping("/{id}")
    public ModelAndView getExamById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("exam");
        final Exam exam = examService.findById(id);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + id);
        } else {
            mav.addObject("exam", exam);
        }
        return mav;
    }
    
    // POST /exams/request - Request new exam (create without appointment)
    @PostMapping("/request")
    public ModelAndView requestExam(
            @RequestParam(value = "patientId", required = true) final UUID patientId,
            @RequestParam(value = "medicId", required = true) final UUID medicId,
            @RequestParam(value = "description", required = true) final String description,
            @RequestParam(value = "type", required = true) final String type,
            @RequestParam(value = "orderFile", required = false) final MultipartFile orderFile) {
        
        try {
            // Prepare order file bytes
            byte[] orderFileBytes = null;
            if (orderFile != null && !orderFile.isEmpty()) {
                orderFileBytes = orderFile.getBytes();
            }
            
            // Create the exam without appointment using service
            final Exam exam = examService.createWithoutAppointment(patientId, medicId, description, type, orderFileBytes);
            
            // Redirect to exam detail
            return new ModelAndView("redirect:/exams/" + exam.getId());
            
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-request-form");
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
            mav.addObject("patientId", patientId);
            mav.addObject("medicId", medicId);
            mav.addObject("description", description);
            mav.addObject("type", type);
            return mav;
        }
    }
    
    // POST /exams/upload-result - Upload exam result file
    @PostMapping("/upload-result")
    public ModelAndView uploadExamResult(
            @RequestParam(value = "examId", required = true) final UUID examId,
            @RequestParam(value = "resultFile", required = true) final MultipartFile resultFile) {
        
        try {
            // Validate file
            if (resultFile.isEmpty()) {
                throw new IllegalArgumentException("Result file is required");
            }
            
            // Upload result using service business logic
            final Exam updatedExam = examService.uploadResult(examId, resultFile.getBytes());
            
            // Redirect to exam detail
            return new ModelAndView("redirect:/exams/" + updatedExam.getId());
            
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            mav.addObject("examId", examId);
            return mav;
        }
    }
    
    // GET /exams/request/new - Show exam request form
    @GetMapping("/request/new")
    public ModelAndView newExamRequestForm(@RequestParam(value = "patientId", required = true) final UUID patientId) {
        final ModelAndView mav = new ModelAndView("exam-request-form");
        
        // Validate patient exists
        final PatientDto patientDto = patientService.findById(patientId);
        if (patientDto == null) {
            mav.addObject("error", "Patient not found with id: " + patientId);
        } else {
            mav.addObject("patient", patientDto);
        }
        
        mav.addObject("patientId", patientId);
        return mav;
    }
    
    // GET /exams/upload/new - Show result upload form
    @GetMapping("/upload/new")
    public ModelAndView newUploadForm(@RequestParam(value = "examId", required = true) final UUID examId) {
        final ModelAndView mav = new ModelAndView("exam-upload-form");
        
        // Validate exam exists
        final Exam exam = examService.findById(examId);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + examId);
        } else {
            mav.addObject("exam", exam);
        }
        
        mav.addObject("examId", examId);
        return mav;
    }
}
