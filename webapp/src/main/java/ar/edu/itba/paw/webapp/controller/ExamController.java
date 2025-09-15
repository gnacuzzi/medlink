package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.ExamForm;
import ar.edu.itba.paw.webapp.form.ExamResultForm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

import javax.servlet.http.HttpServletRequest;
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
    @GetMapping({"", "/"})
    public ModelAndView getExams(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "page", defaultValue = "0") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            final HttpServletRequest request) {


        final boolean isPatient = request.isUserInRole("ROLE_PATIENT");
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        LOGGER.info("User authentication: name={}, isPatient={}, authorities={}",
                auth != null ? auth.getName() : "null",
                isPatient,
                auth != null ? auth.getAuthorities() : "null");

        UUID effectivePatientId;

        if (isPatient) {
            final String username = auth.getName();
            LOGGER.info("User is patient, looking up patient record for username: {}", username);

            final Patient me = patientService.findByEmail(username);

            LOGGER.info("Patient lookup result: {}", me != null ? "found" : "not found");

            if (me == null) {
                LOGGER.error("Patient record not found for username: {}", username);
                return new ModelAndView("redirect:/");
            }
            
            effectivePatientId = me.getId();
            LOGGER.info("Found patient record: id={}, name={} {}", effectivePatientId, me.getFirstName(), me.getLastName());
        } else {
            LOGGER.info("User is not patient, using provided patientId: {}", patientId);
            if (patientId == null) {
                LOGGER.warn("No patientId provided for non-patient user, redirecting to patients");
                return new ModelAndView("redirect:/patients");
            }
            effectivePatientId = patientId;
        }

        LOGGER.info("Querying exams with effectivePatientId={}, medicId={}, page={}, size={}",
                effectivePatientId, medicId, page, size);

        final PaginatedResult<Exam> pageResult = examService.findAllPaginated(
                null,
                effectivePatientId,
                null,
                page < 1 ? 1 : page,
                size < 1 ? 10 : size > 100 ? 100 : size,
                medicId
        );
        
        LOGGER.info("Query returned {} exams, totalItems={}, currentPage={}, totalPages={}", 
                pageResult.getItems().size(), 
                pageResult.getTotalItems(), 
                pageResult.getCurrentPage(), 
                pageResult.getTotalPages());

        final ModelAndView mav = new ModelAndView("exams");
        mav.addObject("exams", pageResult.getItems());
        mav.addObject("paginatedResult", pageResult);

        if (!isPatient) {
            mav.addObject("patientId", effectivePatientId);
            LOGGER.info("Added patientId to model for non-patient user");
        }

        LOGGER.info("Returning view 'exams' with {} exam records", pageResult.getItems().size());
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

            // todo: que pasa con este redirect si el usuario no esta logueado
            return new ModelAndView("redirect:/exams/" + examId.toString());

        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            mav.addObject("examId", examId);
            LOGGER.error("Error uploading result for exam ID {}: {}", examId, e.getMessage());
            return mav;
        }
    }
}
