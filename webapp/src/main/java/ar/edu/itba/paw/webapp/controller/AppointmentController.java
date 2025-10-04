package ar.edu.itba.paw.webapp.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.AppointmentNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidPathException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.model.TimeSlotDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.form.AppointmentForm;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final ScheduleService scheduleService;

    @Autowired
    public AppointmentController(final AppointmentService appointmentService, final MedicService medicService,
            final PatientService patientService, final ScheduleService scheduleService) {
        this.appointmentService = appointmentService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getAppointments(
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @RequestParam(value = "past", defaultValue = "false") final boolean past) {
        
        LOGGER.info("Appointments list request - medicId: {}, patientId: {}, page: {}, size: {}, past: {}", 
                   medicId, patientId, page, size, past);
        
        return getAppointmentsInternal(medicId, patientId, page, size, past);
    }

    private ModelAndView getAppointmentsInternal(
            final UUID medicId,
            final UUID patientId,
            final int page,
            final int size,
            final boolean isPast) {
        
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated()) {
                LOGGER.warn("Unauthenticated access attempt to appointments");
                return new ModelAndView("redirect:/login");
            }

            PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
            UUID roleId = pawUserDetails.getRoleId();
            boolean isPatient = pawUserDetails.isPatient();
            String username = auth.getName();
            
            LOGGER.info("Appointments request - user: {}, role: {} (ID: {}), requesting {} appointments", 
                       username, isPatient ? "patient" : "medic", roleId, isPast ? "past" : "upcoming");

            // Always use the same view, let the JSP handle the display logic
            String viewName = isPatient ? "patient-appointments" : "medic-appointments";

            final ModelAndView mav = new ModelAndView(viewName);
            
            // Set active navigation
            mav.addObject("activeNav", "appointments");
            
            // Add past flag to the model for JSP logic
            mav.addObject("isPast", isPast);

            // Configure date filters based on appointment type
            LocalDateTime fromDate = isPast ? null : LocalDateTime.now();
            LocalDateTime toDate = isPast ? LocalDateTime.now() : null;
            boolean isDescending = isPast;
            
            LOGGER.info("Querying appointments with date filter - from: {}, to: {}, descending: {}", 
                       fromDate, toDate, isDescending);

            PaginatedResult<Appointment> paginatedAppointments;

            if (isPatient) {
                paginatedAppointments = appointmentService.findAll(medicId, roleId, fromDate, toDate, isDescending, page, size);
                LOGGER.info("Patient {} requesting appointments with medicId filter: {}", username, medicId);
            } else {
                paginatedAppointments = appointmentService.findAll(roleId, patientId, fromDate, toDate, isDescending, page, size);
                LOGGER.info("Medic {} requesting appointments with patientId filter: {}", username, patientId);
            }

            mav.addObject("paginatedResult", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            String appointmentType = isPast ? "past appointments" : "upcoming appointments";
            LOGGER.info("Successfully retrieved {} {} for {} {} (page {} of {}, total: {})",
                    paginatedAppointments.getItems().size(), appointmentType, 
                    isPatient ? "patient" : "medic", username,
                    paginatedAppointments.getCurrentPage(), paginatedAppointments.getTotalPages(),
                    paginatedAppointments.getTotalItems());
                    
            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving appointments - medicId: {}, patientId: {}, page: {}, past: {}: {}", 
                        medicId, patientId, page, isPast, e.getMessage(), e);
            
            final ModelAndView mav = new ModelAndView("appointments");
            mav.addObject("error", "Error retrieving appointments");
            mav.addObject("appointments", java.util.Collections.emptyList());
            return mav;
        }
    }

    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ModelAndView getAppointmentById(@PathVariable final UUID id) {
        LOGGER.info("Appointment detail request for ID: {}", id);
        
        try {
            final Appointment appointment = appointmentService.findById(id);
            
            if (appointment == null) {
                LOGGER.warn("Appointment not found for ID: {}", id);
                return new ModelAndView("redirect:/appointments");
            }
            
            // Get user role for sidebar navigation and access validation
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated()) {
                LOGGER.warn("Unauthenticated access attempt to appointment: {}", id);
                return new ModelAndView("redirect:/login");
            }
            
            PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
            boolean isPatient = pawUserDetails.isPatient();
            UUID roleId = pawUserDetails.getRoleId();
            String username = auth.getName();
            
            if (!appointmentService.canUserAccessAppointment(id, roleId, isPatient)) {
                LOGGER.warn("Access denied to appointment {} for user {} (role: {}, roleId: {})", 
                           id, username, isPatient ? "patient" : "medic", roleId);
                return new ModelAndView("redirect:/appointments");
            }
            
            LOGGER.info("Successfully retrieved appointment {} for user {} - patient: {} {}, medic: {} {}, date: {}", 
                       id, username,
                       appointment.getPatient().getFirstName(), appointment.getPatient().getLastName(),
                       appointment.getMedic().getFirstName(), appointment.getMedic().getLastName(),
                       appointment.getAppointmentAt());
            
            final ModelAndView mav = new ModelAndView("appointment");
            mav.addObject("appointment", appointment);
            mav.addObject("isPatient", isPatient);
            
            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving appointment with ID {}: {}", id, e.getMessage(), e);
            return new ModelAndView("redirect:/appointments");
        }
    }

    @GetMapping("/create")
    public ModelAndView selectAppointmentUser(
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @RequestParam(value = "showAll", defaultValue = "false") final boolean showAll,
            // Patient filters
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "idNumber", required = false) final String idNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName,
            // Medic filters
            @RequestParam(value = "specialty", required = false) final String specialty,
            @RequestParam(value = "licenseNumber", required = false) final String licenseNumber) {
        
        LOGGER.info("User selection for appointment creation - page: {}, size: {}, showAll: {}, filters: affiliate={}, id={}, coverage={}, specialty={}, license={}", 
                   page, size, showAll, affiliateNumber, idNumber, coverageName, specialty, licenseNumber);
        
        try {
            final ModelAndView mav = new ModelAndView("create-appointment-user");

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated()) {
                LOGGER.warn("Unauthenticated access attempt to appointment creation");
                return new ModelAndView("redirect:/login");
            }
            
            PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
            
            UUID roleId = pawUserDetails.getRoleId();
            boolean isPatient = pawUserDetails.isPatient();
            String username = auth.getName();
            
            LOGGER.info("Appointment creation user selection - user: {}, role: {} (ID: {}), showAll: {}", 
                       username, isPatient ? "patient" : "medic", roleId, showAll);
            
            mav.addObject("isPatient", isPatient);
            mav.addObject("currentRoleId", roleId);
            mav.addObject("showAll", showAll);
            
            if (isPatient) {
                // Patient selecting medics
                LOGGER.info("Patient {} selecting medics with filters - specialty: {}, license: {}", 
                           username, specialty, licenseNumber);
                
                PaginatedResult<Medic> paginatedMedics;
                if (showAll) {
                    paginatedMedics = medicService.findAllPaginated(null, specialty, licenseNumber, page, size);
                    LOGGER.info("Loading all available medics for patient {}", username);
                } else {
                    paginatedMedics = appointmentService.findMedicsByPatient(roleId, specialty, licenseNumber, page, size);
                    LOGGER.info("Loading associated medics for patient {}", username);
                }
                
                mav.addObject("paginatedResult", paginatedMedics);
                mav.addObject("medics", paginatedMedics.getItems());
                mav.addObject("specialty", specialty);
                mav.addObject("licenseNumber", licenseNumber);
                
                LOGGER.info("Loaded {} medics for patient {} appointment selection (page {} of {}, total: {})", 
                    paginatedMedics.getItems().size(), username, paginatedMedics.getCurrentPage(), 
                    paginatedMedics.getTotalPages(), paginatedMedics.getTotalItems());
            } else {
                // Medic selecting patients
                LOGGER.info("Medic {} selecting patients with filters - affiliate: {}, id: {}, coverage: {}", 
                           username, affiliateNumber, idNumber, coverageName);
                
                PaginatedResult<Patient> paginatedPatients;
                if (showAll) {
                    paginatedPatients = patientService.findAllPaginated(
                        affiliateNumber, idNumber, coverageName, null, page, size);
                    LOGGER.info("Loading all available patients for medic {}", username);
                } else {
                    paginatedPatients = appointmentService.findPatientsByMedic(
                        roleId, affiliateNumber, idNumber, coverageName, null, page, size);
                    LOGGER.info("Loading associated patients for medic {}", username);
                }
                
                mav.addObject("paginatedResult", paginatedPatients);
                mav.addObject("patients", paginatedPatients.getItems());
                mav.addObject("affiliateNumber", affiliateNumber);
                mav.addObject("idNumber", idNumber);
                mav.addObject("coverageName", coverageName);
                
                LOGGER.info("Loaded {} patients for medic {} appointment selection (page {} of {}, total: {})", 
                    paginatedPatients.getItems().size(), username, paginatedPatients.getCurrentPage(),
                    paginatedPatients.getTotalPages(), paginatedPatients.getTotalItems());
            }
            
            return mav;
        } catch (Exception e) {
            LOGGER.error("Error loading users for appointment selection - page: {}, showAll: {}: {}", 
                        page, showAll, e.getMessage(), e);
            
            final ModelAndView mav = new ModelAndView("create-appointment-user");
            mav.addObject("error", "Error loading users for selection");
            return mav;
        }
    }

    @GetMapping("/create-generic")
    public ModelAndView createGenericAppointmentForm(final AppointmentForm form) {
        final ModelAndView mav = new ModelAndView("create-generic-appointment-form");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();
        
        mav.addObject("isPatient", isPatient);
        mav.addObject("currentRoleId", roleId);
        
        // Si es paciente, cargar lista de médicos
        if (isPatient) {
            try {
                List<Medic> availableMedics = medicService.findAll(null, null, null);
                mav.addObject("availableMedics", availableMedics);
                LOGGER.info("Loaded {} medics for patient appointment creation", availableMedics.size());
            } catch (Exception e) {
                LOGGER.error("Error loading medics", e);
                mav.addObject("availableMedics", new ArrayList<>());
            }
        } else {
            // Si es médico, cargar lista de pacientes
            try {
                List<Patient> availablePatients = patientService.findAll(null, null, null, null);
                mav.addObject("availablePatients", availablePatients);
                LOGGER.info("Loaded {} patients for medic appointment creation", availablePatients.size());
            } catch (Exception e) {
                LOGGER.error("Error loading patients", e);
                mav.addObject("availablePatients", new ArrayList<>());
            }
        }
        
        if (form != null) {
            mav.addObject("appointmentForm", form);
        } else {
            mav.addObject("appointmentForm", new AppointmentForm());
        }

        return mav;
    }

    @PostMapping("/create-generic")
    public ModelAndView createGenericAppointment(
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, 
            final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        try {
            if (errors.hasErrors()) {
                return createGenericAppointmentForm(form);
            }

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            LOGGER.info("Generic appointment created successfully: Medic {}, Patient {}", 
                form.getMedicId(), form.getPatientId());
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment", e);
            redirectAttributes.addFlashAttribute("error", "Error creating appointment: " + e.getMessage());
            return createGenericAppointmentForm(form);
        }
    }

    @GetMapping("/create/{otherRoleId}")
    public ModelAndView requestAppointmentForm(@PathVariable final UUID otherRoleId,
            final AppointmentForm form, final BindingResult errors) {
        final ModelAndView mav = new ModelAndView("create-appointment-form");

        if (otherRoleId == null) {
            throw new InvalidPathException("Medic ID and patient ID cannot be null");
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());

        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        UUID medicId = isPatient ? otherRoleId : roleId;
        UUID patientId = isPatient ? roleId : otherRoleId;

        Medic medic = medicService.findById(medicId);
        if (medic == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }
        mav.addObject("medic", medic);

        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " not found");
        }
        mav.addObject("patient", patient);

        if (form != null) {
            form.setMedicId(medicId);
            form.setPatientId(patientId);
            mav.addObject("appointmentForm", form);
        }

        mav.addObject("otherRoleId", otherRoleId);
        mav.addObject("isPatient", isPatient);
        mav.addObject("errors", errors);

        List<LocalDate> availableDates = getAvailableDates();
        mav.addObject("availableDates", 
            availableDates.stream()
                .map(this::toUtilDate)
                .toList()
        );
        mav.addObject("medicSchedules", getMedicSchedulesForDisplay(medicId));
        
        // Generate available slots using the service for each date
        Map<String, List<TimeSlotDto>> allSlots = new LinkedHashMap<>();
        for (LocalDate date : availableDates) {
            String dateKey = date.toString(); // yyyy-MM-dd format
            List<TimeSlotDto> slots = appointmentService.getTimeSlotsAvailableByDate(medicId, patientId, date);
            allSlots.put(dateKey, slots);
        }
        mav.addObject("availableSlots", allSlots);

        return mav;
    }

    @PostMapping("/create/{otherRoleId}")
    public ModelAndView createAppointment(@PathVariable final UUID otherRoleId,
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        
        LOGGER.info("Appointment creation request - otherRoleId: {}, appointmentAt: {}, reason: '{}'", 
                   otherRoleId, form.getAppointmentAt(), form.getReason());
        
        try {
            if (errors.hasErrors()) {
                LOGGER.warn("Appointment creation failed due to validation errors - otherRoleId: {}, errors: {}", 
                           otherRoleId, errors.getFieldErrors().size());
                return requestAppointmentForm(otherRoleId, form, errors);
            }
            
            LOGGER.info("Creating appointment - medicId: {}, patientId: {}, datetime: {}", 
                       form.getMedicId(), form.getPatientId(), form.getAppointmentAt());

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            LOGGER.info("Appointment created successfully - ID: {}, medic: {}, patient: {}, datetime: {}", 
                       appointment.getId(), form.getMedicId(), form.getPatientId(), form.getAppointmentAt());
            
            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment - medicId: {}, patientId: {}, datetime: {}: {}", 
                        form.getMedicId(), form.getPatientId(), form.getAppointmentAt(), e.getMessage(), e);
            
            final ModelAndView errorMav = requestAppointmentForm(otherRoleId, form, errors);
            errorMav.addObject("error", "Error creating appointment: " + e.getMessage());
            return errorMav;
        }
    }

    // Helper method to get medic's schedules for display
    private List<Schedule> getMedicSchedulesForDisplay(UUID medicId) {
        try {
            return scheduleService.getMedicSchedules(medicId);
        } catch (Exception e) {
            LOGGER.error("Error getting medic schedules for display: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    // Helper method to get available dates (next 30 days)
    private List<LocalDate> getAvailableDates() {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 30; i++) {
            dates.add(today.plusDays(i));
        }

        return dates;
    }



    private Date toUtilDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @PostMapping("/{id:[0-9a-fA-F\\-]{36}}/cancel")
    public ModelAndView cancelAppointment(@PathVariable final UUID id, 
                                        final RedirectAttributes redirectAttributes) {
        LOGGER.info("Appointment cancellation request for ID: {}", id);
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = (PawUserDetails) auth.getPrincipal();
        UUID currentRoleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();
        
        if (!appointmentService.canUserCancelAppointment(id, currentRoleId, isPatient)) {
            throw new AppointmentNotFoundException("You don't have permission to cancel this appointment");
        }
        
        appointmentService.delete(id);
        LOGGER.info("Appointment cancelled successfully - ID: {}", id);
        
        redirectAttributes.addFlashAttribute("successMessageCode", "appointment.cancel.success");
        return new ModelAndView("redirect:/appointments");
    }

}
