package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.ExamForm;
import ar.edu.itba.paw.webapp.form.ExamResultForm;
import ar.edu.itba.paw.webapp.form.ExamCommentForm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import java.util.Optional;
import java.util.UUID;

import javax.validation.Valid;

@Controller
@RequestMapping("/exams")
public class ExamController {

    private final static Logger LOGGER = LoggerFactory.getLogger(ExamController.class);

    private final ExamService examService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    @Autowired
    public ExamController(final ExamService examService,
            final PatientService patientService,
            final AppointmentService appointmentService) {
        this.examService = examService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    // GET /exams?patientId=uuid - Get exams by patient ID
    @GetMapping({ "", "/" })
    public ModelAndView getExams(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "page", defaultValue = "0") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Patient") final Patient currentPatient) {

        LOGGER.info("Exam list request - isPatient: {}, patientId param: {}, medicId param: {}, page: {}, size: {}",
                isPatient, patientId, medicId, page, size);

        UUID effectivePatientId;

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.info("Authenticated patient requesting own exams");

            if (currentPatient == null) {
                LOGGER.error("Patient record not found for authenticated user");
                return new ModelAndView("redirect:/");
            }

            effectivePatientId = currentPatient.getId();
            LOGGER.info("Patient access granted - patientId: {}, name: {} {}",
                    effectivePatientId, currentPatient.getFirstName(), currentPatient.getLastName());
        } else {
            LOGGER.info("Medic requesting exams for patientId param: {}", patientId);

            if (patientId == null) {
                LOGGER.warn("Medic user attempted to access exams without specifying patientId");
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

            LOGGER.info("Querying exams - effectivePatientId: {}, medicId param: {}, page: {}, size:{}",
                    effectivePatientId, medicId, safePage, safeSize);

            final PaginatedResult<Exam> pageResult = examService.findAllPaginated(
                    null,
                    effectivePatientId,
                    null,
                    safePage,
                    safeSize,
                    medicId);

            LOGGER.info("Successfully retrieved {} exams (total: {}, page: {} of {}) for patient: {}",
                    pageResult.getItems().size(), pageResult.getTotalItems(), pageResult.getCurrentPage(),
                    pageResult.getTotalPages(), effectivePatientId);

            final ModelAndView mav = new ModelAndView("exams");
            mav.addObject("exams", pageResult.getItems());
            mav.addObject("paginatedResult", pageResult);

            if (!Boolean.TRUE.equals(isPatient)) {
                mav.addObject("patientId", effectivePatientId);
                LOGGER.info("Added patientId to model for medic user");
            }

            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving exams for patientId: {}, medicId: {}: {}",
                    effectivePatientId, medicId, e.getMessage(), e);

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
            @RequestParam(value = "appointmentId", required = false) final UUID appointmentId,
            final ExamForm form,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Medic") final Medic currentMedic) {

        LOGGER.info("Exam creation form request - isPatient: {}, patientId: {}, appointmentId: {}", isPatient,
                patientId, appointmentId);

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient attempted to access exam creation form for patient {}", patientId);
            throw new PageNotFoundException();
        }

        try {
            if (currentMedic == null) {
                LOGGER.error("Medic record not found for authenticated user");
                throw new PageNotFoundException();
            }

            Patient patient;
            Appointment appointment = null;

            if (appointmentId != null) {
                // Get appointment and validate ownership
                appointment = appointmentService.findById(appointmentId);
                if (appointment == null) {
                    LOGGER.warn("Appointment not found for ID: {} (requested by medic)", appointmentId);
                    throw new PageNotFoundException();
                }

                // Verify the medic owns this appointment
                if (!appointment.getMedic().getId().equals(currentMedic.getId())) {
                    LOGGER.warn("Medic {} attempted to create exam for appointment {} owned by medic {}",
                            currentMedic.getId(), appointmentId, appointment.getMedic().getId());
                    throw new PageNotFoundException();
                }

                if (!appointment.getPatient().getId().equals(patientId)) {
                    LOGGER.warn("Invalid state reached: appointment {} owned by patient {} is not owned by patient {}",
                            appointmentId, appointment.getPatient().getId(), patientId);
                    throw new InvalidStateException();
                }

                patient = appointment.getPatient();
                LOGGER.info(
                        "Exam creation from appointment form authorized - medic: {} {} (ID: {}), appointment: {}, patient: {} {} (ID: {})",
                        currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId(),
                        appointmentId, patient.getFirstName(), patient.getLastName(), patient.getId());
            } else {
                patient = patientService.findById(patientId);
                if (patient == null) {
                    LOGGER.warn("Patient not found for ID: {} (requested by medic)", patientId);
                    throw new PageNotFoundException();
                }

                LOGGER.info("Exam creation form authorized - medic: {} {} (ID: {}), patient: {} {} (ID: {})",
                        currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId(),
                        patient.getFirstName(), patient.getLastName(), patient.getId());
            }

            final ModelAndView mav = new ModelAndView("exam-request-form");
            mav.addObject("patient", patient);
            mav.addObject("currentMedic", currentMedic);
            if (appointment != null) {
                mav.addObject("appointment", appointment);
            }

            if (form != null) {
                form.setPatientId(patient.getId());
                form.setMedicId(currentMedic.getId());
                form.setAppointmentId(appointmentId);
                mav.addObject("examForm", form);
            } else {
                ExamForm newForm = new ExamForm();
                newForm.setPatientId(patient.getId());
                newForm.setMedicId(currentMedic.getId());
                newForm.setAppointmentId(appointmentId);
                mav.addObject("examForm", newForm);
            }

            return mav;
        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error loading exam creation form for patientId: {}: {}", patientId, e.getMessage(), e);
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
            @ModelAttribute("Medic") final Medic currentMedic) {

        final String medicEmail = currentMedic != null ? currentMedic.getEmail() : null;
        LOGGER.info("Exam creation request - medic: {}, patientId: {}, type: {}, description: '{}'",
                medicEmail, patientId, form.getType(), form.getDescription());

        try {
            if (Boolean.TRUE.equals(isPatient)) {
                LOGGER.warn("Patient attempted to create exam for patient {}", patientId);
                throw new PageNotFoundException();
            }

            if (errors.hasErrors()) {
                LOGGER.warn("Exam creation failed due to validation errors - medic: {}, patientId: {}, errors: {}",
                        medicEmail, patientId, errors.getFieldErrors().size());
                return requestExamForm(form.getPatientId(), form.getAppointmentId(), form, isPatient, currentMedic);
            }

            // Validate file uploads
            boolean hasAnyFile = form.getOrderFiles() != null && form.getOrderFiles().stream()
                    .anyMatch(f -> f != null && !f.isEmpty());

            if (!hasAnyFile) {
                LOGGER.warn("Exam creation failed - no order files provided by medic: {}, patientId: {}",
                        medicEmail, patientId);
                errors.rejectValue("orderFiles", "examForm.orderFiles.required");
                return requestExamForm(form.getPatientId(), form.getAppointmentId(), form, isPatient, currentMedic);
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

            LOGGER.info("Creating exam with {} order files (total size: {} bytes) - medic: {}, patientId: {}",
                    fileCount, totalSize, medicEmail, patientId);

            examService.create(
                    form.getPatientId(),
                    form.getMedicId(),
                    form.getDescription(),
                    form.getType(),
                    orderFiles,
                    form.getAppointmentId());

            LOGGER.info("Exam created successfully - medic: {}, patient: {}, type: {}, files: {}",
                    medicEmail, form.getPatientId(), form.getType(), fileCount);

            redirectAttributes.addFlashAttribute("successMessageCode", "exam.request.success");

            // Redirect based on whether exam was created from appointment
            if (form.getAppointmentId() != null) {
                return new ModelAndView("redirect:/appointments/" + form.getAppointmentId().toString());
            } else {
                return new ModelAndView("redirect:/patients/" + form.getPatientId().toString());
            }

        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error creating exam - medic: {}, patientId: {}, type: {}: {}",
                    medicEmail, form.getPatientId(), form.getType(), e.getMessage(), e);

            final ModelAndView mav = requestExamForm(form.getPatientId(), form.getAppointmentId(), form, isPatient,
                    currentMedic);
            mav.addObject("error", "Error requesting exam: " + e.getMessage());
            return mav;
        }
    }

    // GET /exams/upload-result/{examId}
    @GetMapping("/upload-result/{examId}")
    public ModelAndView uploadExamResultForm(@PathVariable final UUID examId,
            @ModelAttribute("examResultForm") final ExamResultForm form,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("User") final Optional<User> currentUser,
            @ModelAttribute("Patient") final Patient currentPatient) {

        final String username = currentUser != null && currentUser.isPresent() ? currentUser.get().getEmail() : null;

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
        }

        if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
            LOGGER.warn("User {} tried to access upload form for exam {} that already has result files",
                    username, examId);
            return new ModelAndView("redirect:/exams/" + examId.toString());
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
            final RedirectAttributes redirectAttributes,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("User") final Optional<User> currentUser,
            @ModelAttribute("Patient") final Patient currentPatient) {

        final String username = currentUser != null && currentUser.isPresent() ? currentUser.get().getEmail() : null;
        LOGGER.info("Result upload request - user: {}, examId: {}", username, examId);

        form.setExamId(examId);

        try {
            final Exam exam = examService.findById(examId);
            if (exam == null) {
                LOGGER.warn("Result upload failed - exam not found: {}", examId);
                throw new PageNotFoundException();
            }

            if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
                LOGGER.warn("Result upload denied - exam {} already has results (user: {})", examId, username);
                return new ModelAndView("redirect:/exams/" + examId.toString());
            }

            LOGGER.info("Result upload authorized - patient: {} uploading for exam: {}", username, examId);

            if (errors.hasErrors()) {
                LOGGER.warn("Result upload failed due to validation errors - user: {}, examId: {}, errors: {}",
                        username, examId, errors.getFieldErrors().size());
                return uploadExamResultForm(examId, form, isPatient, currentUser, currentPatient);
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
                        username, examId);
                final ModelAndView mav = new ModelAndView("exam-upload-form");
                mav.addObject("error", "No files were uploaded");
                mav.addObject("exam", exam);
                mav.addObject("examResultForm", form);
                return mav;
            }

            LOGGER.info("Uploading {} result files (total size: {} bytes) for exam: {} by patient: {}",
                    fileCount, totalSize, examId, username);

            examService.addResultFiles(examId, resultFiles);

            LOGGER.info("Result files uploaded successfully - examId: {}, patient: {}, files: {}, totalSize: {} bytes",
                    examId, username, fileCount, totalSize);

            return new ModelAndView("redirect:/exams/" + examId.toString());

        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error uploading results - user: {}, examId: {}: {}",
                    username, examId, e.getMessage(), e);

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
            @ModelAttribute("Medic") final Medic currentMedic) {

        final ModelAndView mav = new ModelAndView("exam-comment-form");

        final Exam exam = examService.findById(examId);
        if (exam == null) {
            throw new PageNotFoundException();
        }

        // Aseguramos que el form tenga el ID del path y el comentario existente si lo
        // hay
        if (form != null) {
            if (form.getExamId() == null) {
                form.setExamId(examId);
            }
            // Si estoy modificando arego el comentario existente para poder editarlo
            if (form.getComment() == null && exam.getResultResponse() != null
                    && !exam.getResultResponse().trim().isEmpty()) {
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
            @ModelAttribute("Medic") final Medic currentMedic) {

        final String medicEmail = currentMedic != null ? currentMedic.getEmail() : null;
        LOGGER.info("Comment submission request - medic: {}, examId: {}", medicEmail, examId);

        // Forzamos coherencia: el ID es el del path
        form.setExamId(examId);

        if (errors.hasErrors()) {
            LOGGER.warn("Comment submission failed due to validation errors - medic: {}, examId: {}, errors: {}",
                    medicEmail, examId, errors.getFieldErrors().size());
            return addCommentForm(examId, form, isPatient, currentMedic);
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
                    isUpdate ? "update" : "addition", examId, medicEmail,
                    currentExam.getPatient().getFirstName(), currentExam.getPatient().getLastName(),
                    isUpdate ? "previous" : "new");

            if (isUpdate) {
                LOGGER.info("Updating existing comment for exam {} (previous length: {} chars, new length: {} chars)",
                        examId, previousComment != null ? previousComment.length() : 0, form.getComment().length());
            }

            // Llamamos al método update con los valores actuales y el nuevo comentario
            examService.update(examId,
                    currentExam.getDescription(),
                    currentExam.getType(),
                    form.getComment());

            LOGGER.info("Comment {} successfully for exam {} by medic {}",
                    isUpdate ? "updated" : "added", examId, medicEmail);

            redirectAttributes.addFlashAttribute("successMessageCode", "exam.comment.success");
            return new ModelAndView("redirect:/exams/" + examId);

        } catch (PageNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("Error {} comment for exam {} by medic {}: {}",
                    "adding/updating", examId, medicEmail, e.getMessage(), e);

            final ModelAndView mav = new ModelAndView("exam-comment-form");
            mav.addObject("error", "Error adding comment: " + e.getMessage());
            mav.addObject("examId", examId);
            return mav;
        }
    }

    @DeleteMapping("/{examId}/{fileId}")
    public ModelAndView removeResultFile(@PathVariable final UUID examId, @PathVariable final UUID fileId) {
        try {
            examService.removeResultFile(examId, fileId);
            LOGGER.info("Exam file deleted successfully - examId: {}, fileId: {}", examId, fileId);
            return new ModelAndView("redirect:/exams/" + examId);
        } catch (Exception e) {
            LOGGER.error("Error deleting exam file: {}", fileId, e);
            return new ModelAndView("redirect:/exams/" + examId);
        }
    }

}
