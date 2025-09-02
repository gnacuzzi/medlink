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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.validation.Valid;

@Controller
@RequestMapping("/exams")
public class ExamController {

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
        final ExamDto exam = examService.findById(id);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + id);
        } else {
            mav.addObject("exam", exam);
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
            @Valid @ModelAttribute("examForm") final ExamForm form, final BindingResult errors) {

        try {
            if (errors.hasErrors()) {
                return requestExamForm(form.getPatientId(), form);
            }

            List<File> orderFiles = new ArrayList<>();
            for (MultipartFile orderFile : form.getOrderFiles()) {
                orderFiles.add(new File(orderFile.getOriginalFilename(), orderFile.getBytes()));
            }

            final CreateExamRequestDto examRequest = new CreateExamRequestDto(form.getPatientId(), form.getMedicId(),
                    form.getDescription(), form.getType(), orderFiles);
            examService.create(examRequest);

            return new ModelAndView("redirect:/exams?patientId=" + examRequest.getPatientId().toString());
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-request-form");
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
            return mav;
        }
    }

    @GetMapping("/upload-result")
    public ModelAndView uploadExamResultForm(@RequestParam(value = "examId", required = true) final UUID examId,
            final ExamResultForm form) {
        final ModelAndView mav = new ModelAndView("exam-upload-form");
        final ExamDto exam = examService.findById(examId);
        if (exam == null) {
            mav.addObject("error", "Exam not found with id: " + examId);
        } else {
            mav.addObject("exam", exam);
        }
        if (form != null) {
            form.setExamId(examId);
            mav.addObject("examResultForm", form);
        }
        return mav;
    }

    // POST /exams/upload-result - Upload exam result file
    @PostMapping("/upload-result")
    public ModelAndView uploadExamResult(
            @Valid @ModelAttribute("examResultForm") final ExamResultForm form, final BindingResult errors) {

        try {
            if (errors.hasErrors()) {
                return uploadExamResultForm(form.getExamId(), form);
            }

            List<File> resultFiles = new ArrayList<>();
            for (MultipartFile resultFile : form.getResultFiles()) {
                resultFiles.add(new File(resultFile.getOriginalFilename(), resultFile.getBytes()));
            }

            examService.addResultFiles(form.getExamId(), resultFiles);

            return new ModelAndView("redirect:/exams/" + form.getExamId().toString());
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            mav.addObject("examId", form.getExamId());
            return mav;
        }
    }
}
