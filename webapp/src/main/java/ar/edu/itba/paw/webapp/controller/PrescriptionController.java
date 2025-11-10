package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.PrescriptionForm;
import ar.edu.itba.paw.webapp.form.RequestRefillPrescriptionForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController {

    private final static Logger LOGGER = LoggerFactory.getLogger(PrescriptionController.class);

    private final PrescriptionService prescriptionService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    private final RequestPrescriptionService requestPrescriptionService;

    @Autowired
    public PrescriptionController(final PrescriptionService prescriptionService,
            final PatientService patientService,
            final AppointmentService appointmentService, final RequestPrescriptionService requestPrescriptionService) {
        this.prescriptionService = prescriptionService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.requestPrescriptionService = requestPrescriptionService;
    }

    // GET /prescriptions?patientId=uuid - Get prescriptions by patient ID
    @GetMapping({ "", "/" })
    public ModelAndView getPrescriptions(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Patient") final Patient currentPatient) {

        LOGGER.info(
                "Prescription list request - isPatient: {}, patientId param: {}, medicId param: {}, page: {}, size: {}",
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
            LOGGER.info("Medic requesting prescription for patientId param: {}", patientId);

            if (patientId == null) {
                LOGGER.warn("Medic user attempted to access prescriptions without specifying patientId");
                return new ModelAndView("redirect:/patients");
            }
            effectivePatientId = patientId;
        }

        // Validate and sanitize pagination parameters
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : (size > 100 ? 100 : size);

        if (page != safePage || size != safeSize) {
            LOGGER.info("Pagination parameters adjusted - original: page={}, size={}, adjusted: page={}, size={}",
                    page, size, safePage, safeSize);
        }

        LOGGER.info("Querying prescriptions - effectivePatientId: {}, medicId param: {}, page: {}, size:{}",
                effectivePatientId, medicId, safePage, safeSize);

        final PaginatedResult<Prescription> pageResult = prescriptionService.findAllPaginated(
                null,
                effectivePatientId,
                null,
                safePage,
                safeSize,
                medicId);

        LOGGER.info("Successfully retrieved {} prescriptions (total: {}, page: {} of {}) for patient: {}",
                pageResult.getItems().size(), pageResult.getTotalItems(), pageResult.getCurrentPage(),
                pageResult.getTotalPages(), effectivePatientId);

        final ModelAndView mav = new ModelAndView("prescriptions");
        mav.addObject("prescriptions", pageResult.getItems());
        mav.addObject("paginatedResult", pageResult);

        mav.addObject("currentPage", pageResult.getCurrentPage());
        mav.addObject("totalPages", pageResult.getTotalPages());
        mav.addObject("totalItems", pageResult.getTotalItems());
        mav.addObject("pageSize", pageResult.getPageSize());
        mav.addObject("hasNext", pageResult.hasNext());
        mav.addObject("hasPrevious", pageResult.hasPrevious());

        mav.addObject("activeNav", "prescriptions");
        if (medicId != null) {
            mav.addObject("medicId", medicId);
        }

        if (!Boolean.TRUE.equals(isPatient)) {
            mav.addObject("patientId", effectivePatientId);
            LOGGER.info("Added patientId to model for medic user");
        }

        return mav;
    }

    // GET /prescriptions/{id} - Get specific prescription by ID
    @GetMapping("/{id}")
    public ModelAndView getPrescriptionById(@PathVariable final UUID id,
                                            @RequestParam(value = "patientId", required = false) final UUID patientId,
                                            @RequestParam(value = "medicId", required = false) final UUID medicId,
                                            @RequestParam(value = "page", defaultValue = "1") final int page,
                                            @RequestParam(value = "size", defaultValue = "10") final int size,
                                            @ModelAttribute("isPatient") final Boolean isPatient,
                                            @ModelAttribute(value = "Patient", binding = false) final Patient currentPatient) {
        LOGGER.info("Prescription detail request for ID: {}", id);
        final ModelAndView mav = new ModelAndView("prescription");
        final Prescription prescription = prescriptionService.findById(id);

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
            LOGGER.info("Medic requesting requestprescription for patientId param: {}", patientId);

            if (patientId == null) {
                LOGGER.warn("Medic user attempted to access requestprescriptions without specifying patientId");
                return new ModelAndView("redirect:/patients");
            }
            effectivePatientId = patientId;
        }

        // Validate and sanitize pagination parameters
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : (size > 100 ? 100 : size);

        if (page != safePage || size != safeSize) {
            LOGGER.info("Pagination parameters adjusted - original: page={}, size={}, adjusted: page={}, size={}",
                    page, size, safePage, safeSize);
        }

        LOGGER.info("Querying requestprescriptions - effectivePatientId: {}, medicId param: {}, page: {}, size:{}",
                effectivePatientId, medicId, safePage, safeSize);

        final PaginatedResult<RequestPrescription> pageResult = requestPrescriptionService.findAllPaginated(
                effectivePatientId,
                null,
                null,
                null,
                safePage,
                safeSize);

        // Check if there's a pending request for this specific prescription (for patients only)
        boolean hasPendingRequest = false;
        if (Boolean.TRUE.equals(isPatient)) {
            hasPendingRequest = requestPrescriptionService.hasPendingRequestForPrescription(id, effectivePatientId);
            LOGGER.info("Checked for pending requests for prescription {}: hasPendingRequest={}", id, hasPendingRequest);
        }

        LOGGER.info("Successfully retrieved {} requestPrescriptions (total: {}, page: {} of {}) for patient: {}",
                pageResult.getItems().size(), pageResult.getTotalItems(), pageResult.getCurrentPage(),
                pageResult.getTotalPages(), effectivePatientId);

        if (prescription == null) {
            LOGGER.warn("Prescription not found for ID: {}", id);
            throw new PageNotFoundException();
        }

        LOGGER.info("Successfully retrieved prescription - ID: {}, patient: {} {}, medic: {} {}, frequency: {}",
                id, prescription.getPatient().getFirstName(), prescription.getPatient().getLastName(),
                prescription.getMedic().getFirstName(), prescription.getMedic().getLastName(),
                prescription.getFrequency());

        mav.addObject("prescription", prescription);

        mav.addObject("requestPrescriptions", pageResult.getItems());
        mav.addObject("paginatedResult", pageResult);
        mav.addObject("hasPendingRequest", hasPendingRequest);

        mav.addObject("currentPage", pageResult.getCurrentPage());
        mav.addObject("totalPages", pageResult.getTotalPages());
        mav.addObject("totalItems", pageResult.getTotalItems());
        mav.addObject("pageSize", pageResult.getPageSize());
        mav.addObject("hasNext", pageResult.hasNext());
        mav.addObject("hasPrevious", pageResult.hasPrevious());

        if (medicId != null) {
            mav.addObject("medicId", medicId);
        }

        if (!Boolean.TRUE.equals(isPatient)) {
            mav.addObject("patientId", effectivePatientId);
            LOGGER.info("Added patientId to model for medic user");
        }

        return mav;
    }

    @GetMapping("/create/{patientId}")
    public ModelAndView requestPrescriptionForm(@PathVariable final UUID patientId,
            @RequestParam(value = "appointmentId", required = false) final UUID appointmentId,
            final PrescriptionForm form,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Medic") final Medic currentMedic,
            HttpServletRequest request) {

        LOGGER.info("Prescription creation form request - isPatient: {}, patientId: {}, appointmentId: {}", isPatient,
                patientId, appointmentId);

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient attempted to access prescription creation form for patient {}", patientId);
            throw new PageNotFoundException();
        }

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
                LOGGER.warn("Medic {} attempted to create prescription for appointment {} owned by medic {}",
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
                    "Prescription creation from appointment form authorized - medic: {} {} (ID: {}), appointment: {}, patient: {} {} (ID: {})",
                    currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId(),
                    appointmentId, patient.getFirstName(), patient.getLastName(), patient.getId());
        } else {
            patient = patientService.findById(patientId);
            if (patient == null) {
                LOGGER.warn("Patient not found for ID: {} (requested by medic)", patientId);
                throw new PageNotFoundException();
            }

            LOGGER.info("Prescription creation form authorized - medic: {} {} (ID: {}), patient: {} {} (ID: {})",
                    currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId(),
                    patient.getFirstName(), patient.getLastName(), patient.getId());
        }

        final ModelAndView mav = new ModelAndView("prescription-form");
        mav.addObject("patient", patient);
        mav.addObject("currentMedic", currentMedic);

        // Set back URL based on appointmentId presence. Use the servlet context path
        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        String backUrl;
        if (appointmentId != null) {
            backUrl = contextPath + "/appointments/" + appointmentId;
            mav.addObject("appointmentId", appointmentId);
        } else {
            backUrl = contextPath + "/patients/" + patientId;
        }
        mav.addObject("backUrl", backUrl);

        if (appointment != null) {
            mav.addObject("appointment", appointment);
        }

        if (form != null) {
            form.setPatientId(patient.getId());
            form.setMedicId(currentMedic.getId());
            form.setAppointmentId(appointmentId);
            mav.addObject("prescriptionForm", form);
        } else {
            PrescriptionForm newForm = new PrescriptionForm();
            newForm.setPatientId(patient.getId());
            newForm.setMedicId(currentMedic.getId());
            newForm.setAppointmentId(appointmentId);
            mav.addObject("prescriptionForm", newForm);
        }

        Object fileErrors = request.getAttribute("fileErrors");
        if (fileErrors != null) {
            mav.addObject("fileErrors", fileErrors);
        }
        Object globalUploadError = request.getAttribute("globalUploadError");
        if (globalUploadError != null) {
            mav.addObject("globalUploadError", globalUploadError);
        }

        return mav;

    }

    // POST /prescriptions/request - Request new prescription (create without
    // appointment)
    @PostMapping("/create/{patientId}")
    public ModelAndView requestPrescription(
            @PathVariable final UUID patientId,
            @Valid @ModelAttribute("prescriptionForm") final PrescriptionForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Medic") final Medic currentMedic,
            HttpServletRequest request) throws java.io.IOException {

        final String medicEmail = currentMedic != null ? currentMedic.getEmail() : null;
        LOGGER.info("Prescription creation request - medic: {}, patientId: {}, frequency: {}, description: '{}'",
                medicEmail, patientId, form.getFrequency(), form.getDescription());

        if (Boolean.TRUE.equals(isPatient)) {
            LOGGER.warn("Patient attempted to create prescription for patient {}", patientId);
            throw new PageNotFoundException();
        }

        if (errors.hasErrors()) {
            LOGGER.warn("Prescription creation failed due to validation errors - medic: {}, patientId: {}, errors: {}",
                    medicEmail, patientId, errors.getFieldErrors().size());
            return requestPrescriptionForm(form.getPatientId(), form.getAppointmentId(), form, isPatient,
                    currentMedic, request);
        }

        // Validate file uploads
        boolean hasAnyFile = form.getPrescriptionFiles() != null && form.getPrescriptionFiles().stream()
                .anyMatch(f -> f != null && !f.isEmpty());

        if (!hasAnyFile) {
            LOGGER.warn("Prescription creation failed - no prescriptions files provided by medic: {}, patientId: {}",
                    medicEmail, patientId);
            errors.rejectValue("prescriptionFiles", "prescriptionFiles.required");
            return requestPrescriptionForm(form.getPatientId(), form.getAppointmentId(), form, isPatient,
                    currentMedic, request);
        }

        // Process uploaded files
        List<File> orderFiles = new ArrayList<>();
        int fileCount = 0;
        long totalSize = 0;

        for (MultipartFile orderFile : form.getPrescriptionFiles()) {
            if (orderFile != null && !orderFile.isEmpty()) {
                fileCount++;
                totalSize += orderFile.getSize();
                orderFiles.add(new File(orderFile.getOriginalFilename(), orderFile.getBytes()));
                LOGGER.info("Processing prescription file - name: '{}', size: {} bytes",
                        orderFile.getOriginalFilename(), orderFile.getSize());
            }
        }

        LOGGER.info("Creating prescription with {} order files (total size: {} bytes) - medic: {}, patientId: {}",
                fileCount, totalSize, medicEmail, patientId);

        LOGGER.info("Creating exam with {} prescription files (total size: {} bytes) - medic: {}, patientId: {}",
                fileCount, totalSize, medicEmail, patientId);

        prescriptionService.create(
                form.getPatientId(),
                form.getMedicId(),
                form.getDescription(),
                form.getFrequency(),
                orderFiles,
                form.getAppointmentId());

        LOGGER.info("Prescription created successfully - medic: {}, patient: {}, frequency: {}, files: {}",
                medicEmail, form.getPatientId(), form.getFrequency(), fileCount);

        redirectAttributes.addFlashAttribute("successMessageCode", "prescription.request.success");

        // Redirect based on appointmentId presence
        if (form.getAppointmentId() != null) {
            return new ModelAndView("redirect:/appointments/" + form.getAppointmentId().toString());
        } else {
            return new ModelAndView("redirect:/patients/" + form.getPatientId().toString());
        }

    }

    @GetMapping("/refill/{prescriptionId}")
    public ModelAndView requestRefillForm(@PathVariable final UUID prescriptionId,
                                          final RequestRefillPrescriptionForm form,
                                          @ModelAttribute("isPatient") final Boolean isPatient,
                                          @ModelAttribute("Patient") final Patient currentPatient,
                                          final HttpServletRequest request) {

        if (!Boolean.TRUE.equals(isPatient) || currentPatient == null) {
            LOGGER.warn("Non-patient or anonymous user attempted to request a refill: prescription {}", prescriptionId);
            throw new PageNotFoundException();
        }

        final Prescription prescription = prescriptionService.findById(prescriptionId);
        if (prescription == null) {
            LOGGER.warn("Prescription not found for id {} when requesting refill", prescriptionId);
            throw new PageNotFoundException();
        }

        if (!prescription.getPatient().getId().equals(currentPatient.getId())) {
            LOGGER.warn("Patient {} attempted to request refill for prescription {} owned by {}", currentPatient.getId(), prescriptionId, prescription.getPatient().getId());
            throw new PageNotFoundException();
        }

        form.setOldPrescriptionId(prescriptionId);
        form.setPatientId(currentPatient.getId());

        final ModelAndView mav = new ModelAndView("request-refill-form");
        mav.addObject("prescription", prescription);
        mav.addObject("patient", currentPatient);
        mav.addObject("requestRefillForm", form);

        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        mav.addObject("backUrl", contextPath + "/prescriptions/" + prescriptionId);

        return mav;
    }

    @PostMapping("/refill/{prescriptionId}")
    public ModelAndView requestRefill(@PathVariable final UUID prescriptionId,
                                      @Valid @ModelAttribute("requestRefillForm") final RequestRefillPrescriptionForm form,
                                      final BindingResult errors,
                                      final RedirectAttributes redirectAttributes,
                                      @ModelAttribute("isPatient") final Boolean isPatient,
                                      @ModelAttribute("Patient") final Patient currentPatient,
                                      final HttpServletRequest request) {

        if (!Boolean.TRUE.equals(isPatient) || currentPatient == null) {
            LOGGER.warn("Non-patient or anonymous user attempted to submit a refill: prescription {}", prescriptionId);
            throw new PageNotFoundException();
        }

        if (form.getOldPrescriptionId() == null || !form.getOldPrescriptionId().equals(prescriptionId) || form.getPatientId() == null
                || !form.getPatientId().equals(currentPatient.getId())) {
            LOGGER.warn("Refill form mismatch: path prescription {}, form prescription {}, current patient {}", prescriptionId, form.getOldPrescriptionId(), currentPatient != null ? currentPatient.getId() : null);
            throw new PageNotFoundException();
        }

        if (errors.hasErrors()) {
            LOGGER.warn("Refill request validation errors for prescription {}: {}", prescriptionId, errors.getFieldErrors().size());
            return requestRefillForm(prescriptionId, form, isPatient, currentPatient, request);
        }

        requestPrescriptionService.requestRefill(form.getOldPrescriptionId(), form.getPatientId(), form.getPatientReason());

        redirectAttributes.addFlashAttribute("successMessageCode", "request.refill.success");

        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        return new ModelAndView("redirect:" + contextPath + "/prescriptions/" + prescriptionId);
    }


}
