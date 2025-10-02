package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.*;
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
    @GetMapping({"", "/"})
    public ModelAndView getExams(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "page", defaultValue = "0") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("currentUsername") final String currentUsername) {

        LOGGER.info("Exam list request - user: {}, isPatient: {}, patientId: {}, medicId: {}, page: {}, size: {}", 
                   currentUsername, isPatient, patientId, medicId, page, size);

        UUID effectivePatientId;

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.info("Patient user {} requesting own exams", currentUsername);

            final Patient me = patientService.findByEmail(currentUsername);

            if (me == null) {
                LOGGER.error("Patient record not found for authenticated user: {}", currentUsername);
                return new ModelAndView("redirect:/");
            }
            
            effectivePatientId = me.getId();
            LOGGER.info("Patient access granted - user: {}, patientId: {}, name: {} {}", 
                       currentUsername, effectivePatientId, me.getFirstName(), me.getLastName());
        } else {
            LOGGER.info("Medic user {} requesting exams for patientId: {}", currentUsername, patientId);
            
            if (patientId == null) {
                LOGGER.warn("Medic user {} attempted to access exams without specifying patientId", currentUsername);
                return new ModelAndView("redirect:/patients");
            }
            effectivePatientId = patientId;
        }

        try {
            // Validate and sanitize pagination parameters
            int safePage = page < 1 ? 1 : page;
            int safeSize = size < 1 ? 10 : (size > 100 ? 100 : size);
            
            if (page != safePage || size != safeSize) {
                LOGGER.info("Pagination parameters adjusted - original: page={}, size={}, adjusted: page={}, size={}", 
                           page, size, safePage, safeSize);
            }

            LOGGER.info("Querying exams - effectivePatientId: {}, medicId: {}, page: {}, size: {}",
                    effectivePatientId, medicId, safePage, safeSize);

            final PaginatedResult<Exam> pageResult = examService.findAllPaginated(
                    null,
                    effectivePatientId,
                    null,
                    safePage,
                    safeSize,
                    medicId
            );
            
            LOGGER.info("Successfully retrieved {} exams (total: {}, page: {} of {}) for patient: {}", 
                    pageResult.getItems().size(), pageResult.getTotalItems(), 
                    pageResult.getCurrentPage(), pageResult.getTotalPages(), effectivePatientId);

            final ModelAndView mav = new ModelAndView("exams");
            mav.addObject("exams", pageResult.getItems());
            mav.addObject("paginatedResult", pageResult);

            if (!Boolean.TRUE.equals(isPatient)) {
                mav.addObject("patientId", effectivePatientId);
                LOGGER.info("Added patientId to model for medic user: {}", currentUsername);
            }

            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving exams for user: {}, patientId: {}, medicId: {}: {}", 
                        currentUsername, effectivePatientId, medicId, e.getMessage(), e);
            
            final ModelAndView mav = new ModelAndView("exams");
            mav.addObject("error", "Error retrieving exams");
            mav.addObject("exams", new ArrayList<>());
            return mav;
        }
    }


    // GET /exams/{id} - Get specific exam by ID
    @GetMapping("/{id}")
    public ModelAndView getExamById(@PathVariable final UUID id) {
        LOGGER.info("Exam detail request for ID: {}", id);
        
        try {
            final ModelAndView mav = new ModelAndView("exam");
            final Exam exam = examService.findById(id);
            
            if (exam == null) {
                LOGGER.warn("Exam not found for ID: {}", id);
                throw new PageNotFoundException();
            }
            
            LOGGER.info("Successfully retrieved exam - ID: {}, patient: {} {}, medic: {} {}, type: {}", 
                       id, exam.getPatient().getFirstName(), exam.getPatient().getLastName(),
                       exam.getMedic().getFirstName(), exam.getMedic().getLastName(), exam.getType());
            
            mav.addObject("exam", exam);
            return mav;
        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error retrieving exam with ID {}: {}", id, e.getMessage(), e);
            throw new PageNotFoundException();
        }
    }

    @GetMapping("/create/{patientId}")
    public ModelAndView requestExamForm(@PathVariable final UUID patientId,
            final ExamForm form,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("currentUsername") final String currentUsername) {
        
        LOGGER.info("Exam creation form request - user: {}, isPatient: {}, patientId: {}", 
                   currentUsername, isPatient, patientId);
        
        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient user {} attempted to access exam creation form for patient {}", 
                       currentUsername, patientId);
            throw new PageNotFoundException();
        }

        try {
            final Medic currentMedic = medicService.findByEmail(currentUsername);
            if (currentMedic == null) {
                LOGGER.error("Medic record not found for authenticated user: {}", currentUsername);
                throw new PageNotFoundException();
            }

            Patient patient = patientService.findById(patientId);
            if (patient == null) {
                LOGGER.warn("Patient not found for ID: {} (requested by medic: {})", patientId, currentUsername);
                throw new PageNotFoundException();
            }
            
            LOGGER.info("Exam creation form authorized - medic: {} {} (ID: {}), patient: {} {} (ID: {})", 
                       currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId(),
                       patient.getFirstName(), patient.getLastName(), patient.getId());
            
            final ModelAndView mav = new ModelAndView("exam-request-form");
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
        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error loading exam creation form for user: {}, patientId: {}: {}", 
                        currentUsername, patientId, e.getMessage(), e);
            throw new PageNotFoundException();
        }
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

        LOGGER.info("Exam creation request - user: {}, patientId: {}, type: {}, description: '{}'", 
                   currentUsername, patientId, form.getType(), form.getDescription());

        try {
            if (Boolean.TRUE.equals(isPatient)) {
                LOGGER.warn("Patient user {} attempted to create exam for patient {}", currentUsername, patientId);
                throw new PageNotFoundException();
            }

            if (errors.hasErrors()) {
                LOGGER.warn("Exam creation failed due to validation errors - user: {}, patientId: {}, errors: {}", 
                           currentUsername, patientId, errors.getFieldErrors().size());
                return requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
            }

            // Validate file uploads
            boolean hasAnyFile = form.getOrderFiles() != null && form.getOrderFiles().stream()
                    .anyMatch(f -> f != null && !f.isEmpty());
            
            if (!hasAnyFile) {
                LOGGER.warn("Exam creation failed - no order files provided by user: {}, patientId: {}", 
                           currentUsername, patientId);
                errors.rejectValue("orderFiles", "examForm.orderFiles.required");
                return requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
            }

            // Process uploaded files
            List<File> orderFiles = new ArrayList<>();
            int fileCount = 0;
            long totalSize = 0;
            
            for (MultipartFile orderFile : form.getOrderFiles()) {
                if (orderFile != null && !orderFile.isEmpty()) {
                    fileCount++;
                    totalSize += orderFile.getSize();
                    orderFiles.add(new File(orderFile.getOriginalFilename(), orderFile.getBytes()));
                    LOGGER.info("Processing order file - name: '{}', size: {} bytes", 
                               orderFile.getOriginalFilename(), orderFile.getSize());
                }
            }
            
            LOGGER.info("Creating exam with {} order files (total size: {} bytes) - user: {}, patientId: {}", 
                       fileCount, totalSize, currentUsername, patientId);

            examService.create(
                    form.getPatientId(),
                    form.getMedicId(),
                    form.getDescription(),
                    form.getType(),
                    orderFiles
            );

            LOGGER.info("Exam created successfully - medic: {}, patient: {}, type: {}, files: {}", 
                       currentUsername, form.getPatientId(), form.getType(), fileCount);
            
            redirectAttributes.addFlashAttribute("successMessageCode", "exam.request.success");
            return new ModelAndView("redirect:/patients/" + form.getPatientId().toString());
            
        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error creating exam - user: {}, patientId: {}, type: {}: {}", 
                        currentUsername, form.getPatientId(), form.getType(), e.getMessage(), e);
            
            final ModelAndView mav = requestExamForm(form.getPatientId(), form, isPatient, currentUsername);
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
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
        
        LOGGER.info("Result upload request - user: {}, examId: {}", currentUsername, examId);
        
        form.setExamId(examId);

        try {
            final Exam exam = examService.findById(examId);
            if (exam == null) {
                LOGGER.warn("Result upload failed - exam not found: {}", examId);
                throw new PageNotFoundException();
            }

            if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
                LOGGER.warn("Result upload denied - exam {} already has results (user: {})", examId, currentUsername);
                return new ModelAndView("redirect:/exams/" + examId.toString());
            }

            if (!Boolean.TRUE.equals(isPatient)) {
                LOGGER.warn("Result upload denied - non-patient user {} attempted to upload results for exam {}", 
                           currentUsername, examId);
                throw new PageNotFoundException();
            }

            final Patient currentPatient = patientService.findByEmail(currentUsername);
            if (currentPatient == null || !currentPatient.getId().equals(exam.getPatient().getId())) {
                LOGGER.error("Result upload security violation - patient {} attempted to upload results for exam {} (owner: {})", 
                           currentUsername, examId, exam.getPatient().getUser().getEmail());
                throw new PageNotFoundException();
            }
            
            LOGGER.info("Result upload authorized - patient: {} uploading for exam: {}", currentUsername, examId);

            if (errors.hasErrors()) {
                LOGGER.warn("Result upload failed due to validation errors - user: {}, examId: {}, errors: {}", 
                           currentUsername, examId, errors.getFieldErrors().size());
                return uploadExamResultForm(examId, form, isPatient, currentUsername);
            }

            // Process uploaded result files
            List<File> resultFiles = new ArrayList<>();
            int fileCount = 0;
            long totalSize = 0;
            
            for (MultipartFile mf : form.getResultFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    fileCount++;
                    totalSize += mf.getSize();
                    resultFiles.add(new File(mf.getOriginalFilename(), mf.getBytes()));
                    LOGGER.info("Processing result file - name: '{}', size: {} bytes", 
                               mf.getOriginalFilename(), mf.getSize());
                }
            }
            
            if (fileCount == 0) {
                LOGGER.warn("Result upload failed - no files provided by user: {}, examId: {}", 
                           currentUsername, examId);
                final ModelAndView mav = new ModelAndView("exam-upload-form");
                mav.addObject("error", "No files were uploaded");
                mav.addObject("exam", exam);
                mav.addObject("examResultForm", form);
                return mav;
            }
            
            LOGGER.info("Uploading {} result files (total size: {} bytes) for exam: {} by patient: {}", 
                       fileCount, totalSize, examId, currentUsername);

            examService.addResultFiles(examId, resultFiles);
            
            LOGGER.info("Result files uploaded successfully - examId: {}, patient: {}, files: {}, totalSize: {} bytes", 
                       examId, currentUsername, fileCount, totalSize);

            return new ModelAndView("redirect:/exams/" + examId.toString());

        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error uploading results - user: {}, examId: {}: {}", 
                        currentUsername, examId, e.getMessage(), e);
            
            final ModelAndView mav = new ModelAndView("exam-upload-form");
            mav.addObject("error", "Error uploading result: " + e.getMessage());
            
            try {
                final Exam exam = examService.findById(examId);
                mav.addObject("exam", exam);
            } catch (Exception ignored) {
                LOGGER.error("Additional error retrieving exam {} for error page", examId);
            }
            
            mav.addObject("examResultForm", form);
            return mav;
        }
    }

    // GET /exams/add-comment/{examId}
    @GetMapping("/add-comment/{examId}")
    public ModelAndView addCommentForm(@PathVariable final UUID examId,
                                       @ModelAttribute("examCommentForm") final ExamCommentForm form,
                                       @ModelAttribute("isPatient") final Boolean isPatient,
                                       @ModelAttribute("currentUsername") final String currentUsername) {
        
        // Solo los médicos pueden añadir comentarios
        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient user {} tried to access comment form for exam {}", currentUsername, examId);
            throw new PageNotFoundException();
        }
        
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
                                   final RedirectAttributes redirectAttributes,
                                   @ModelAttribute("isPatient") final Boolean isPatient,
                                   @ModelAttribute("currentUsername") final String currentUsername) {
        
        LOGGER.info("Comment submission request - user: {}, examId: {}", currentUsername, examId);
        
        // Solo los médicos pueden añadir comentarios
        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient user {} attempted to add comment to exam {}", currentUsername, examId);
            throw new PageNotFoundException();
        }
        
        // Forzamos coherencia: el ID es el del path
        form.setExamId(examId);

        if (errors.hasErrors()) {
            LOGGER.warn("Comment submission failed due to validation errors - user: {}, examId: {}, errors: {}", 
                       currentUsername, examId, errors.getFieldErrors().size());
            return addCommentForm(examId, form, isPatient, currentUsername);
        }

        try {
            // Obtenemos el examen actual para preservar los valores existentes
            final Exam currentExam = examService.findById(examId);
            if (currentExam == null) {
                LOGGER.warn("Comment submission failed - exam not found: {}", examId);
                throw new PageNotFoundException();
            }
            
            String previousComment = currentExam.getResultResponse();
            boolean isUpdate = previousComment != null && !previousComment.trim().isEmpty();
            
            LOGGER.info("Comment {} for exam {} - medic: {}, patient: {} {}, {} comment", 
                       isUpdate ? "update" : "addition", examId, currentUsername,
                       currentExam.getPatient().getFirstName(), currentExam.getPatient().getLastName(),
                       isUpdate ? "previous" : "new");
            
            if (isUpdate) {
                LOGGER.info("Updating existing comment for exam {} (previous length: {} chars, new length: {} chars)", 
                           examId, previousComment.length(), form.getComment().length());
            }

            // Llamamos al método update con los valores actuales y el nuevo comentario
            examService.update(examId, 
                             currentExam.getDescription(), 
                             currentExam.getType(), 
                             form.getComment());

            LOGGER.info("Comment {} successfully for exam {} by medic {}", 
                       isUpdate ? "updated" : "added", examId, currentUsername);
            
            redirectAttributes.addFlashAttribute("successMessageCode", "exam.comment.success");
            return new ModelAndView("redirect:/exams/" + examId);
            
        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error {} comment for exam {} by user {}: {}", 
                        "adding/updating", examId, currentUsername, e.getMessage(), e);
            
            final ModelAndView mav = new ModelAndView("exam-comment-form");
            mav.addObject("error", "Error adding comment: " + e.getMessage());
            mav.addObject("examId", examId);
            return mav;
        }
    }

}
