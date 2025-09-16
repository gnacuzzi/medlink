package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.ExamForm;
import ar.edu.itba.paw.webapp.form.ExamResultForm;
import ar.edu.itba.paw.webapp.form.ExamCommentForm;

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
            final Patient patient = patientService.findById(patientId);
            if (patient == null) {
                throw new PageNotFoundException();
            }

            // Get exams by patient ID using the new service method
            final List<Exam> exams = examService.findAll(null, patientId, null);

            mav.addObject("exams", exams);
            mav.addObject("patient", patient);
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
        final Exam exam = examService.findById(id);
        if (exam == null) {
            throw new PageNotFoundException();
        }
        mav.addObject("exam", exam);
        LOGGER.info("Retrieved exam with id: {}", id);
        return mav;
    }

    @GetMapping("/create/{patientId}")
    public ModelAndView requestExamForm(@PathVariable final UUID patientId,
            final ExamForm form) {
        final ModelAndView mav = new ModelAndView("exam-request-form");

        List<Medic> medics = medicService.findAll(null, null, null);
        mav.addObject("medics", medics);

        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            throw new PageNotFoundException();
        }
        mav.addObject("patient", patient);
        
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

            examService.create(
                    form.getPatientId(),
                    form.getMedicId(),
                    form.getDescription(),
                    form.getType(),
                    orderFiles
            );

            redirectAttributes.addFlashAttribute("successMessageCode", "exam.request.success");
            LOGGER.info("Exam requested successfully for patient ID {}", form.getPatientId());
            return new ModelAndView("redirect:/patients/" + form.getPatientId().toString());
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

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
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

    // GET /exams/add-comment/{examId}
    @GetMapping("/add-comment/{examId}")
    public ModelAndView addCommentForm(@PathVariable final UUID examId,
                                       @ModelAttribute("examCommentForm") final ExamCommentForm form) {
        final ModelAndView mav = new ModelAndView("exam-comment-form");

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
        }

        // Aseguramos que el form tenga el ID del path y el comentario existente si lo hay
        if (form != null) {
            if (form.getExamId() == null) {
                form.setExamId(examId);
            }
            // Si estoy modificando arego el comentario existente para poder editarlo
            if (form.getComment() == null && exam.getResultResponse() != null && !exam.getResultResponse().trim().isEmpty()) {
                form.setComment(exam.getResultResponse());
            }
        }
        mav.addObject("exam", exam);
        mav.addObject("examCommentForm", form);

        return mav;
    }

    // POST /exams/add-comment/{examId}
    @PostMapping("/add-comment/{examId}")
    public ModelAndView addComment(@PathVariable final UUID examId,
                                   @Valid @ModelAttribute("examCommentForm") final ExamCommentForm form,
                                   final BindingResult errors,
                                   final RedirectAttributes redirectAttributes) {
        // Forzamos coherencia: el ID es el del path
        form.setExamId(examId);

        if (errors.hasErrors()) {
            return addCommentForm(examId, form);
        }

        try {
            // Obtenemos el examen actual para preservar los valores existentes
            final Exam currentExam = examService.findById(examId);
            if (currentExam == null) {
                throw new PageNotFoundException();
            }

            // Llamamos al método update con los valores actuales y el nuevo comentario
            examService.update(examId, 
                             currentExam.getDescription(), 
                             currentExam.getType(), 
                             form.getComment());

            redirectAttributes.addFlashAttribute("successMessageCode", "exam.comment.success");
            LOGGER.info("Comment added successfully for exam ID {}", examId);
            
            return new ModelAndView("redirect:/exams/" + examId);
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-comment-form");
            mav.addObject("error", "Error adding comment: " + e.getMessage());
            mav.addObject("examId", examId);
            LOGGER.error("Error adding comment for exam ID {}: {}", examId, e.getMessage());
            return mav;
        }
    }

}
