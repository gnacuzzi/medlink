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
    @GetMapping({"", "/"})
    public ModelAndView getExams(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "page", defaultValue = "0") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("currentUsername") final String currentUsername) {

        LOGGER.info("User authentication: username={}, isPatient={}", currentUsername, isPatient);

        UUID effectivePatientId;

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.info("User is patient, looking up patient record for username: {}", currentUsername);

            final Patient me = patientService.findByEmail(currentUsername);

            LOGGER.info("Patient lookup result: {}", me != null ? "found" : "not found");

            if (me == null) {
                LOGGER.error("Patient record not found for username: {}", currentUsername);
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

        if (!Boolean.TRUE.equals(isPatient)) {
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
            final ExamForm form,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("currentUsername") final String currentUsername) {
        final ModelAndView mav = new ModelAndView("exam-request-form");

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient user {} tried to access exam creation form", currentUsername);
            throw new PageNotFoundException();
        }

        final Medic currentMedic = medicService.findByEmail(currentUsername);
        if (currentMedic == null) {
            LOGGER.error("Medic record not found for username: {}", currentUsername);
            throw new PageNotFoundException();
        }

        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            throw new PageNotFoundException();
        }
        
        mav.addObject("patient", patient);
        mav.addObject("currentMedic", currentMedic);
        
        if (form != null) {
            form.setPatientId(patientId);
            form.setMedicId(currentMedic.getId());
            mav.addObject("examForm", form);
        } else {
            ExamForm newForm = new ExamForm();
            newForm.setPatientId(patientId);
            newForm.setMedicId(currentMedic.getId());
            mav.addObject("examForm", newForm);
        }

        return mav;
    }

    // POST /exams/request - Request new exam (create without appointment)
    @PostMapping("/create/{patientId}")
    public ModelAndView requestExam(
            @PathVariable final UUID patientId,
            @Valid @ModelAttribute("examForm") final ExamForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("currentUsername") final String currentUsername) {

        try {
            if (Boolean.TRUE.equals(isPatient)) {
                throw new PageNotFoundException();
            }

            if (errors.hasErrors()) {
                return requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
            }

            boolean hasAnyFile = form.getOrderFiles() != null && form.getOrderFiles().stream()
                    .anyMatch(f -> f != null && !f.isEmpty());
            if (!hasAnyFile) {
                errors.rejectValue("orderFiles", "examForm.orderFiles.required");
                return requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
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
            final ModelAndView mav = requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
            LOGGER.error("Error requesting exam for patient ID {}: {}", form.getPatientId(), e.getMessage());
            return mav;
        }
    }

    // GET /exams/upload-result/{examId}
    @GetMapping("/upload-result/{examId}")
    public ModelAndView uploadExamResultForm(@PathVariable final UUID examId,
                                             @ModelAttribute("examResultForm") final ExamResultForm form,
                                             @ModelAttribute("isPatient") final Boolean isPatient,
                                             @ModelAttribute("currentUsername") final String currentUsername) {

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
        }

        if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
            LOGGER.warn("User {} tried to access upload form for exam {} that already has result files", 
                       currentUsername, examId);
            return new ModelAndView("redirect:/exams/" + examId.toString());
        }

        if (!Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Non-patient user {} tried to access result upload form for exam {}", 
                       currentUsername, examId);
            throw new PageNotFoundException();
        }

        final Patient currentPatient = patientService.findByEmail(currentUsername);
        if (currentPatient == null || !currentPatient.getId().equals(exam.getPatient().getId())) {
            LOGGER.warn("Patient {} tried to access upload form for exam {} that doesn't belong to them", 
                       currentUsername, examId);
            throw new PageNotFoundException();
        }

        final ModelAndView mav = new ModelAndView("exam-upload-form");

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
                                         final BindingResult errors,
                                         @ModelAttribute("isPatient") final Boolean isPatient,
                                         @ModelAttribute("currentUsername") final String currentUsername) {
        form.setExamId(examId);

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
        }

        if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
            LOGGER.warn("User {} tried to upload results for exam {} that already has result files", 
                       currentUsername, examId);
            return new ModelAndView("redirect:/exams/" + examId.toString());
        }

        if (!Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Non-patient user {} tried to upload results for exam {}", 
                       currentUsername, examId);
            throw new PageNotFoundException();
        }

        final Patient currentPatient = patientService.findByEmail(currentUsername);
        if (currentPatient == null || !currentPatient.getId().equals(exam.getPatient().getId())) {
            LOGGER.warn("Patient {} tried to upload results for exam {} that doesn't belong to them", 
                       currentUsername, examId);
            throw new PageNotFoundException();
        }

        if (errors.hasErrors()) {
            return uploadExamResultForm(examId, form, isPatient, currentUsername);
        }

        try {
            List<File> resultFiles = new ArrayList<>();
            for (MultipartFile mf : form.getResultFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    resultFiles.add(new File(mf.getOriginalFilename(), mf.getBytes()));
                }
            }

            examService.addResultFiles(examId, resultFiles);
            LOGGER.info("Result files uploaded successfully for exam ID {} by patient {}", examId, currentUsername);

            return new ModelAndView("redirect:/exams/" + examId.toString());

        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            mav.addObject("exam", exam);
            mav.addObject("examResultForm", form);
            LOGGER.error("Error uploading result for exam ID {}: {}", examId, e.getMessage());
            return mav;
        }
    }
}
