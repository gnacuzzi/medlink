package ar.edu.itba.paw.webapp.controller;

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
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidPathException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.form.AppointmentForm;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final MedicService medicService;
    private final PatientService patientService;

    @Autowired
    public AppointmentController(final AppointmentService appointmentService, final MedicService medicService,
            final PatientService patientService) {
        this.appointmentService = appointmentService;
        this.medicService = medicService;
        this.patientService = patientService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getAppointments(
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "patient-appointments" : "medic-appointments");

        try {
            PaginatedResult<Appointment> paginatedAppointments;

            if (isPatient) {
                paginatedAppointments = appointmentService.findAll(medicId, roleId, null, null, page, size);
            } else {
                paginatedAppointments = appointmentService.findAll(roleId, patientId, null, null, page, size);
            }

            mav.addObject("paginatedResult", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            LOGGER.info("Retrieved {} appointments for {} ID: {} (page {}/{})",
                    paginatedAppointments.getItems().size(), isPatient ? "patient" : "medic", roleId, page,
                    paginatedAppointments.getTotalPages());
        } catch (Exception e) {
            mav.addObject("appointments", java.util.Collections.emptyList());
            LOGGER.error("Error retrieving appointments", e);
        }

        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView getAppointmentById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("appointment");
        final Appointment appointment = appointmentService.findById(id);
        mav.addObject("appointment", appointment);

        // Get user role for sidebar navigation
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        boolean isPatient = pawUserDetails.isPatient();
        mav.addObject("isPatient", isPatient);

        LOGGER.info("Retrieved appointment with ID: {}", id);
        return mav;
    }

    @GetMapping("/create/{otherRoleId}")
    public ModelAndView requestAppointmentForm(@PathVariable final UUID otherRoleId,
            final AppointmentForm form, final String error) {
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

        if (error != null) {
            mav.addObject("error", error);
        }

        return mav;
    }

    @PostMapping("/create/{otherRoleId}")
    public ModelAndView createAppointment(@PathVariable final UUID otherRoleId,
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        try {
            if (errors.hasErrors()) {
                return requestAppointmentForm(otherRoleId, form, null);
            }

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            LOGGER.info("Appointment created successfully for patient ID {}", form.getPatientId());
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment for patient ID {}: {}", form.getPatientId(), e.getMessage());
            return requestAppointmentForm(otherRoleId, form, e.getMessage());
        }
    }

}
