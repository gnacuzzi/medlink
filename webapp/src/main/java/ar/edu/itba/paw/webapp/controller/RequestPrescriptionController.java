package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.ApproveRequestPrescriptionForm;
import ar.edu.itba.paw.webapp.form.CreateRequestPrescriptionForm;
import ar.edu.itba.paw.webapp.form.RejectRequestPrescriptionForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

@Controller
@RequestMapping("/prescriptions-request")
public class RequestPrescriptionController {

    private final static Logger LOGGER = LoggerFactory.getLogger(RequestPrescriptionController.class);

    private final RequestPrescriptionService requestPrescriptionService;

    private final PatientService patientService;

    private final MedicService medicService;

    private final PrescriptionService prescriptionService;

    @Autowired
    public RequestPrescriptionController(RequestPrescriptionService requestPrescriptionService,
                                         PatientService patientService,
                                         MedicService medicService,
                                         PrescriptionService prescriptionService) {
        this.requestPrescriptionService = requestPrescriptionService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.prescriptionService = prescriptionService;
    }

    // GET /prescriptions?patientId=uuid - Get prescriptions by patient ID
    // GET /prescriptions?medicId=uuid - Get prescriptions by medic ID
    @GetMapping({ "", "/" })
    public ModelAndView getRequestPrescriptions(
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "completed", defaultValue = "false") final boolean completed,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("Patient") final Patient currentPatient,
            @ModelAttribute("Medic") final Medic currentMedic) {

        return getRequestPrescriptionsInternal(patientId, medicId, completed, page, size, isPatient, currentPatient, currentMedic);
    }

    private ModelAndView getRequestPrescriptionsInternal(final UUID patientId,
                                                         final UUID medicId,
                                                         final boolean completed,
                                                         final int page,
                                                         final int size,
                                                         final Boolean isPatient,
                                                         final Patient currentPatient,
                                                         final Medic currentMedic) {

        LOGGER.info("RequestPrescription list request - isPatient: {}, patientId param: {}, medicId param: {}, completed: {}, page: {}, size: {}",
                isPatient, patientId, medicId, completed, page, size);

        UUID effectivePatientId = null;
        UUID effectiveMedicId = null;

        if (Boolean.TRUE.equals(isPatient)) {
            if (currentPatient == null) {
                LOGGER.error("Patient record not found for authenticated user");
                return new ModelAndView("redirect:/");
            }
            effectivePatientId = currentPatient.getId();
            LOGGER.info("Patient user accessing their own requests: {}", effectivePatientId);
        } else {
            // Medic accessing requests
            if (currentMedic == null) {
                LOGGER.error("Medic record not found for authenticated user");
                return new ModelAndView("redirect:/");
            }
            
            if (patientId != null) {
                // Medic viewing requests for specific patient
                effectivePatientId = patientId;
                effectiveMedicId = currentMedic.getId();
                LOGGER.info("Medic {} accessing requests for patient: {}", currentMedic.getId(), patientId);
            } else {
                // Medic viewing all their requests from all patients
                effectiveMedicId = currentMedic.getId();
                LOGGER.info("Medic {} accessing all their requests", currentMedic.getId());
            }
        }

        // Validate and sanitize pagination parameters
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 10 : (size > 100 ? 100 : size);

        if (page != safePage || size != safeSize) {
            LOGGER.info("Pagination parameters adjusted - original: page={}, size={}, adjusted: page={}, size={}",
                    page, size, safePage, safeSize);
        }

        final ModelAndView mav = new ModelAndView("request-prescriptions");

        if (!completed) {
            final PaginatedResult<RequestPrescription> pageResult = requestPrescriptionService.findAllPaginated(
                    effectivePatientId,
                    effectiveMedicId,
                    null,
                    RequestPrescriptionStatus.PENDING,
                    safePage,
                    safeSize);

            LOGGER.info("Successfully retrieved {} pending requestPrescriptions (total: {}, page: {} of {}) for patient: {}, medic: {}",
                    pageResult.getItems().size(), pageResult.getTotalItems(), pageResult.getCurrentPage(),
                    pageResult.getTotalPages(), effectivePatientId, effectiveMedicId);

            mav.addObject("requestPrescriptions", pageResult.getItems());
            mav.addObject("paginatedResult", pageResult);
            mav.addObject("currentPage", pageResult.getCurrentPage());
            mav.addObject("totalPages", pageResult.getTotalPages());
            mav.addObject("totalItems", pageResult.getTotalItems());
            mav.addObject("pageSize", pageResult.getPageSize());
            mav.addObject("hasNext", pageResult.hasNext());
            mav.addObject("hasPrevious", pageResult.hasPrevious());
        } else {
            PaginatedResult<RequestPrescription> approvedCountRes = requestPrescriptionService.findAllPaginated(effectivePatientId, effectiveMedicId, null, RequestPrescriptionStatus.APPROVED, 1, 1);
            int totalApproved = approvedCountRes.getTotalItems();
            PaginatedResult<RequestPrescription> approvedAll = totalApproved > 0
                    ? requestPrescriptionService.findAllPaginated(effectivePatientId, effectiveMedicId, null, RequestPrescriptionStatus.APPROVED, 1, totalApproved)
                    : new PaginatedResult<>(Collections.emptyList(), 0, safeSize, 1, 0);

            PaginatedResult<RequestPrescription> rejectedCountRes = requestPrescriptionService.findAllPaginated(effectivePatientId, effectiveMedicId, null, RequestPrescriptionStatus.REJECTED, 1, 1);
            int totalRejected = rejectedCountRes.getTotalItems();
            PaginatedResult<RequestPrescription> rejectedAll = totalRejected > 0
                    ? requestPrescriptionService.findAllPaginated(effectivePatientId, effectiveMedicId, null, RequestPrescriptionStatus.REJECTED, 1, totalRejected)
                    : new PaginatedResult<>(Collections.emptyList(), 0, safeSize, 1, 0);

            List<RequestPrescription> combined = new ArrayList<>();
            combined.addAll(approvedAll.getItems());
            combined.addAll(rejectedAll.getItems());

            int totalCombined = totalApproved + totalRejected;

            int fromIndex = (safePage - 1) * safeSize;
            int toIndex = Math.min(fromIndex + safeSize, combined.size());
            List<RequestPrescription> pageItems = fromIndex >= combined.size() ? Collections.emptyList() : combined.subList(fromIndex, toIndex);

            int totalPages = (int) Math.ceil((double) totalCombined / safeSize);
            PaginatedResult<RequestPrescription> pageResult = new PaginatedResult<>(pageItems, totalCombined, safeSize, safePage, totalPages);

            mav.addObject("requestPrescriptions", pageResult.getItems());
            mav.addObject("paginatedResult", pageResult);
            mav.addObject("currentPage", pageResult.getCurrentPage());
            mav.addObject("totalPages", pageResult.getTotalPages());
            mav.addObject("totalItems", pageResult.getTotalItems());
            mav.addObject("pageSize", pageResult.getPageSize());
            mav.addObject("hasNext", pageResult.hasNext());
            mav.addObject("hasPrevious", pageResult.hasPrevious());
        }

        mav.addObject("activeNav", "request-prescriptions");
        if (effectiveMedicId != null) {
            mav.addObject("medicId", effectiveMedicId);
        }

        if (!Boolean.TRUE.equals(isPatient)) {
            if (effectivePatientId != null) {
                mav.addObject("patientId", effectivePatientId);
                LOGGER.info("Added patientId to model for medic user");
            }
        }

        mav.addObject("completed", completed);

        return mav;
    }

    // GET /prescriptions-request/{id} - Get specific requestPrescription by ID
    @GetMapping("/{id}")
    public ModelAndView getRequestPrescriptionById(@PathVariable final UUID id) {
        LOGGER.info("RequestPrescription detail request for ID: {}", id);
        final ModelAndView mav = new ModelAndView("request-prescription");
        final RequestPrescription requestPrescription = requestPrescriptionService.findById(id);

        if (requestPrescription == null) {
            LOGGER.warn("RequestPrescription not found for ID: {}", id);
            throw new PageNotFoundException();
        }

        // Cargar los archivos de la prescripción original usando PrescriptionService
        Prescription oldPrescriptionWithFiles = prescriptionService.findById(requestPrescription.getOldPrescription().getId());
        if (oldPrescriptionWithFiles != null) {
            requestPrescription.setOldPrescription(oldPrescriptionWithFiles);
            LOGGER.debug("Loaded {} files for old prescription {}", 
                oldPrescriptionWithFiles.getPrescriptionFiles().size(), 
                oldPrescriptionWithFiles.getId());
        }

        // Si hay nueva prescripción (approved), también cargar sus archivos
        if (requestPrescription.getNewPrescription() != null) {
            Prescription newPrescriptionWithFiles = prescriptionService.findById(requestPrescription.getNewPrescription().getId());
            if (newPrescriptionWithFiles != null) {
                requestPrescription.setNewPrescription(newPrescriptionWithFiles);
                LOGGER.debug("Loaded {} files for new prescription {}", 
                    newPrescriptionWithFiles.getPrescriptionFiles().size(), 
                    newPrescriptionWithFiles.getId());
            }
        }

        LOGGER.info("Successfully retrieved requestPrescription - ID: {}, patient: {} {}, medic: {} {}",
                id, requestPrescription.getPatient().getFirstName(), requestPrescription.getPatient().getLastName(),
                requestPrescription.getMedic().getFirstName(), requestPrescription.getMedic().getLastName());

        mav.addObject("requestPrescription", requestPrescription);
        return mav;
    }

    @GetMapping("/approve-request/{prescriptionId}")
    public ModelAndView approveRequestForm(@PathVariable("prescriptionId") final UUID requestId,
                                           @ModelAttribute("Medic") final Medic currentMedic,
                                           final ApproveRequestPrescriptionForm form) {

        if (currentMedic == null) {
            LOGGER.warn("Unauthenticated medic attempted to access approve form for request {}", requestId);
            return new ModelAndView("redirect:/");
        }

        final RequestPrescription req = requestPrescriptionService.findById(requestId);
        if (req == null) {
            LOGGER.warn("RequestPrescription not found for id {}", requestId);
            throw new PageNotFoundException();
        }

        if (!req.getMedic().getId().equals(currentMedic.getId())) {
            LOGGER.warn("Medic {} attempted to approve request {} owned by {}", currentMedic.getId(), requestId, req.getMedic().getId());
            throw new PageNotFoundException();
        }

        final Prescription oldPresc = req.getOldPrescription();
        form.setRequestId(req.getId());
        if (oldPresc != null) {
            form.setDescription(oldPresc.getDescription());
            form.setFrequency(oldPresc.getFrequency());
        }

        final ModelAndView mav = new ModelAndView("approve-request-form");
        mav.addObject("requestPrescription", req);
        mav.addObject("approveRequestForm", form);
        return mav;
    }

    @PostMapping("/approve-request/{prescriptionId}")
    public ModelAndView approveRequest(@PathVariable("prescriptionId") final UUID requestId,
                                       @Valid @ModelAttribute("approveRequestForm") final ApproveRequestPrescriptionForm form,
                                       final BindingResult errors,
                                       final RedirectAttributes redirectAttributes,
                                       @ModelAttribute("Medic") final Medic currentMedic) throws java.io.IOException {

        if (currentMedic == null) {
            LOGGER.warn("Unauthenticated medic attempted to submit approve for request {}", requestId);
            return new ModelAndView("redirect:/");
        }

        final RequestPrescription req = requestPrescriptionService.findById(requestId);
        if (req == null) {
            LOGGER.warn("RequestPrescription not found for id {} on approve submit", requestId);
            throw new PageNotFoundException();
        }

        if (!req.getMedic().getId().equals(currentMedic.getId())) {
            LOGGER.warn("Medic {} attempted to approve request {} owned by {}", currentMedic.getId(), requestId, req.getMedic().getId());
            throw new PageNotFoundException();
        }

        if (errors.hasErrors()) {
            LOGGER.warn("Validation errors approving request {}: {}", requestId, errors.getFieldErrors().size());
            return approveRequestForm(requestId, currentMedic, form);
        }

        java.util.List<ar.edu.itba.paw.model.File> files = new java.util.ArrayList<>();
        if (form.getPrescriptionFiles() != null) {
            for (MultipartFile mf : form.getPrescriptionFiles()) {
                if (mf != null && !mf.isEmpty()) {
                    files.add(new ar.edu.itba.paw.model.File(mf.getOriginalFilename(), mf.getBytes()));
                }
            }
        }

        requestPrescriptionService.approve(requestId, form.getDescription(), form.getFrequency(), form.getDoctorNotes(), files);

        redirectAttributes.addFlashAttribute("successMessageCode", "request.approve.success");

        return new ModelAndView("redirect:/prescriptions-request/" + requestId.toString());
    }

    @GetMapping("/reject-request/{prescriptionId}")
    public ModelAndView rejectRequestForm(@PathVariable("prescriptionId") final UUID requestId,
                                          @ModelAttribute("Medic") final Medic currentMedic,
                                          final RejectRequestPrescriptionForm form) {

        if (currentMedic == null) {
            LOGGER.warn("Unauthenticated medic attempted to access reject form for request {}", requestId);
            return new ModelAndView("redirect:/");
        }

        final RequestPrescription req = requestPrescriptionService.findById(requestId);
        if (req == null) {
            LOGGER.warn("RequestPrescription not found for id {}", requestId);
            throw new PageNotFoundException();
        }

        if (!req.getMedic().getId().equals(currentMedic.getId())) {
            LOGGER.warn("Medic {} attempted to reject request {} owned by {}", currentMedic.getId(), requestId, req.getMedic().getId());
            throw new PageNotFoundException();
        }

        form.setRequestId(req.getId());

        final ModelAndView mav = new ModelAndView("reject-request-form");
        mav.addObject("requestPrescription", req);
        mav.addObject("rejectRequestForm", form);
        return mav;
    }

    @PostMapping("/reject-request/{prescriptionId}")
    public ModelAndView rejectRequest(@PathVariable("prescriptionId") final UUID requestId,
                                      @Valid @ModelAttribute("rejectRequestForm") final RejectRequestPrescriptionForm form,
                                      final BindingResult errors,
                                      final RedirectAttributes redirectAttributes,
                                      @ModelAttribute("Medic") final Medic currentMedic) {

        if (currentMedic == null) {
            LOGGER.warn("Unauthenticated medic attempted to submit reject for request {}", requestId);
            return new ModelAndView("redirect:/");
        }

        final RequestPrescription req = requestPrescriptionService.findById(requestId);
        if (req == null) {
            LOGGER.warn("RequestPrescription not found for id {} on reject submit", requestId);
            throw new PageNotFoundException();
        }

        if (!req.getMedic().getId().equals(currentMedic.getId())) {
            LOGGER.warn("Medic {} attempted to reject request {} owned by {}", currentMedic.getId(), requestId, req.getMedic().getId());
            throw new PageNotFoundException();
        }

        if (errors.hasErrors()) {
            LOGGER.warn("Validation errors rejecting request {}: {}", requestId, errors.getFieldErrors().size());
            return rejectRequestForm(requestId, currentMedic, form);
        }

        requestPrescriptionService.reject(requestId, form.getDoctorNotes());

        redirectAttributes.addFlashAttribute("successMessageCode", "request.reject.success");

        return new ModelAndView("redirect:/prescriptions-request/" + requestId.toString());
    }

    @GetMapping("/create/{oldPrescriptionId}")
    public ModelAndView createRequestForm(
        @PathVariable("oldPrescriptionId") final UUID oldPrescriptionId,
        @ModelAttribute("Patient") final Patient currentPatient,
        final CreateRequestPrescriptionForm form
    ) {
        if (currentPatient != null) {
            form.setPatientId(currentPatient.getId());
        } else {
            LOGGER.warn("Non-authenticated user attempted to access create request prescription form");
            return new ModelAndView("redirect:/login");
        }

        form.setOldPrescriptionId(oldPrescriptionId);
        Prescription oldPrescription = prescriptionService.findById(oldPrescriptionId);
        ModelAndView mav = new ModelAndView("create-request-form", "createRequestForm", form);
        mav.addObject("oldPrescription", oldPrescription);
        return mav;
    }

    @PostMapping("/create/{oldPrescriptionId}")
    public ModelAndView createRequest(
        @PathVariable("oldPrescriptionId") final UUID oldPrescriptionId,
        @Valid @ModelAttribute("createRequestForm") final CreateRequestPrescriptionForm form,
        final BindingResult errors,
        final RedirectAttributes redirectAttributes,
        @ModelAttribute("Patient") final Patient currentPatient
    ) {
        if (currentPatient == null) {
            LOGGER.warn("Non-authenticated user attempted to submit create request prescription form");
            return new ModelAndView("redirect:/login");
        }
        if (errors.hasErrors()) {
            LOGGER.warn("Validation errors creating request prescription for patient {}: {}", currentPatient.getId(), errors.getFieldErrors().size());
            return createRequestForm(oldPrescriptionId, currentPatient, form);
        }

        RequestPrescription request = requestPrescriptionService.requestRefill(oldPrescriptionId, form.getPatientId(), form.getPatientReason());

        redirectAttributes.addFlashAttribute("successMessageCode", "request.create.success");

        return new ModelAndView("redirect:/prescriptions-request/" + request.getId().toString());
    }

}
