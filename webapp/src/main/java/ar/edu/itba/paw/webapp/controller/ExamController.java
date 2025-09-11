package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.dto.CreateExamRequestDto;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.MedicDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.webapp.form.ExamForm;
import ar.edu.itba.paw.webapp.form.ExamResultForm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.validation.Valid;

@Controller
@RequestMapping("/exams")
public class ExamController {

    private final static Logger LOGGER = LoggerFactory.getLogger(ExamController.class);

    private final ExamService examService;
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public ExamController(final ExamService examService,
            final PatientService patientService,
            final MedicService medicService) {
        this.examService = examService;
        this.patientService = patientService;
        this.medicService = medicService;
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
            final List<ExamDto> exams = examService.findAll(null, patientId, null);

            mav.addObject("exams", exams);
            mav.addObject("patient", patientDto);
            mav.addObject("patientId", patientId);
            LOGGER.info("Retrieved {} exams for patient ID {}", exams.size(), patientId);

        } catch (Exception e) {
            mav.addObject("error", "Error retrieving exams: " + e.getMessage());
            mav.addObject("exams", List.of());
            LOGGER.error("Error retrieving exams for patient ID {}: {}", patientId, e.getMessage());
        }

        return mav;
    }

    // GET /exams/{id} - Get specific exam by ID
    @GetMapping("/{id}")
    public ModelAndView getExamById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("exam");
        final ExamDto exam = examService.findById(id);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + id);
            LOGGER.warn("Exam not found with id: {}", id);
        } else {
            mav.addObject("exam", exam);
            LOGGER.info("Retrieved exam with id: {}", id);
        }
        return mav;
    }

    @GetMapping("/create/{patientId}")
    public ModelAndView requestExamForm(@PathVariable final UUID patientId,
            final ExamForm form) {
        final ModelAndView mav = new ModelAndView("exam-request-form");

        List<MedicDto> medics = medicService.findAll(null, null, null);
        mav.addObject("medics", medics);

        PatientDto patient = patientService.findById(patientId);
        if (patient == null) {
            mav.addObject("error", "Patient not found with id: " + patientId);
        } else {
            mav.addObject("patient", patient);
        }
        if (form != null) {
            form.setPatientId(patientId);
            mav.addObject("examForm", form);
        }

        return mav;
    }

    // POST /exams/request - Request new exam (create without appointment)
    @PostMapping("/create/{patientId}")
    public ModelAndView requestExam(
            @PathVariable final UUID patientId,
            @Valid @ModelAttribute("examForm") final ExamForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes) {

        try {
            if (errors.hasErrors()) {
                return requestExamForm(form.getPatientId(), form);
            }

            // Validate that at least one non-empty file was provided
            boolean hasAnyFile = form.getOrderFiles() != null && form.getOrderFiles().stream()
                    .anyMatch(f -> f != null && !f.isEmpty());
            if (!hasAnyFile) {
                errors.rejectValue("orderFiles", "examForm.orderFiles.required");
                return requestExamForm(form.getPatientId(), form);
            }

            List<File> orderFiles = new ArrayList<>();
            for (MultipartFile orderFile : form.getOrderFiles()) {
                orderFiles.add(new File(orderFile.getOriginalFilename(), orderFile.getBytes()));
            }

            final CreateExamRequestDto examRequest = new CreateExamRequestDto(form.getPatientId(), form.getMedicId(),
                    form.getDescription(), form.getType(), orderFiles);
            examService.create(examRequest);

            redirectAttributes.addFlashAttribute("successMessageCode", "exam.request.success");
            LOGGER.info("Exam requested successfully for patient ID {}", form.getPatientId());
            return new ModelAndView("redirect:/patients/" + examRequest.getPatientId().toString());
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-request-form");
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
            LOGGER.error("Error requesting exam for patient ID {}: {}", form.getPatientId(), e.getMessage());
            return mav;
        }
    }

    // GET /exams/upload-result/{examId}
    @GetMapping("/upload-result/{examId}")
    public ModelAndView uploadExamResultForm(@PathVariable final UUID examId,
                                             @ModelAttribute("examResultForm") final ExamResultForm form) {

        final ModelAndView mav = new ModelAndView("exam-upload-form");

        final ExamDto exam = examService.findById(examId);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + examId);
            return mav;
        }

        // Aseguramos que el form tenga el ID del path
        if (form != null && form.getExamId() == null) {
            form.setExamId(examId);
        }
        mav.addObject("exam", exam);
        mav.addObject("examResultForm", form);

        return mav;
    }

    // POST /exams/upload-result/{examId}
    @PostMapping("/upload-result/{examId}")
    public ModelAndView uploadExamResult(@PathVariable final UUID examId,
                                         @Valid @ModelAttribute("examResultForm") final ExamResultForm form,
                                         final BindingResult errors) {
        // Forzamos coherencia: el ID es el del path
        form.setExamId(examId);

        if (errors.hasErrors()) {
            return uploadExamResultForm(examId, form);
        }

        try {
            List<File> resultFiles = new ArrayList<>();
            for (MultipartFile mf : form.getResultFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    resultFiles.add(new File(mf.getOriginalFilename(), mf.getBytes()));
                }
            }

            examService.addResultFiles(examId, resultFiles);
            LOGGER.info("Result files uploaded successfully for exam ID {}", examId);

        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            mav.addObject("examId", examId);
            LOGGER.error("Error uploading result for exam ID {}: {}", examId, e.getMessage());
            return mav;
        }
        ModelAndView mav = new ModelAndView("exam-upload-form-ok");
        mav.addObject("examId", examId);
        mav.addObject("exam", examService.findById(examId));
        return mav;
    }
}
