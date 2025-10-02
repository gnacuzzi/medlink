package ar.edu.itba.paw.webapp.controller;

import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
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
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.form.OfficeInfoForm;
import ar.edu.itba.paw.webapp.form.AppointmentDurationForm;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final static Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ProfileController.class);

    private final MedicService medicService;

    @Autowired
    public ProfileController(final MedicService medicService) {
        this.medicService = medicService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.error("Authentication is null or invalid when accessing profile");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        LOGGER.info("User {} accessing profile page, role: {}, roleId: {}", 
                   pawUserDetails.getUsername(), isPatient ? "patient" : "medic", roleId);

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/medicProfile");

        if (!isPatient) {
            if (roleId == null) {
                LOGGER.error("Medic role ID is null for user: {}", pawUserDetails.getUsername());
                return new ModelAndView("error/500");
            }
            
            try {
                Medic medic = medicService.findById(roleId);
                if (medic == null) {
                    LOGGER.warn("Medic not found for ID: {} (user: {})", roleId, pawUserDetails.getUsername());
                    return new ModelAndView("error/404");
                }
                
                LOGGER.info("Successfully loaded profile for medic ID: {}", roleId);
                mav.addObject("medic", medic);
            } catch (Exception e) {
                LOGGER.error("Error loading medic profile for ID {}: {}", roleId, e.getMessage(), e);
                return new ModelAndView("error/500");
            }
        } else {
            LOGGER.warn("Patient user {} attempted to access medic profile page", pawUserDetails.getUsername());
        }

        return mav;
    }

    @GetMapping("/edit-office-info")
    public ModelAndView editOfficeInfoForm(@ModelAttribute("officeInfoForm") final OfficeInfoForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.error("Authentication is null or invalid when accessing edit office info form");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        LOGGER.info("User {} accessing edit office info form, role: {}", 
                   pawUserDetails.getUsername(), isPatient ? "patient" : "medic");

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editMedicProfile");

        if (!isPatient) {
            if (roleId == null) {
                LOGGER.error("Medic role ID is null for user: {}", pawUserDetails.getUsername());
                return new ModelAndView("error/500");
            }
            
            try {
                final Medic medic = medicService.findById(roleId);
                if (medic != null) {
                    form.setAddress(medic.getAddress());
                    form.setCity(medic.getCity());
                    form.setCountry(medic.getCountry());
                    form.setPostalCode(medic.getPostalCode());
                    
                    LOGGER.info("Successfully loaded office info form for medic ID: {}", roleId);
                    mav.addObject("medic", medic);
                    mav.addObject("officeInfoForm", form);
                } else {
                    LOGGER.warn("Medic with ID {} not found when loading office info form, redirecting to profile", roleId);
                    return new ModelAndView("redirect:/profile");
                }
            } catch (Exception e) {
                LOGGER.error("Error loading office info form for medic ID {}: {}", roleId, e.getMessage(), e);
                return new ModelAndView("error/500");
            }
        } else {
            LOGGER.warn("Patient user {} attempted to access medic office info form", pawUserDetails.getUsername());
        }

        return mav;
    }

    @PostMapping("/edit-office-info")
    public ModelAndView editOfficeInfoSubmit(@Valid @ModelAttribute("officeInfoForm") final OfficeInfoForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.error("Authentication is null or invalid when submitting office info form");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        LOGGER.info("User {} submitting office info form, role: {}", 
                   pawUserDetails.getUsername(), isPatient ? "patient" : "medic");

        if (errors.hasErrors()) {
            LOGGER.warn("Office info form validation errors for medic ID {}: {}", roleId, errors.getAllErrors());
            return editOfficeInfoForm(form);
        }

        if (!isPatient) {
            if (roleId == null) {
                LOGGER.error("Medic role ID is null for user: {} when updating office info", pawUserDetails.getUsername());
                return new ModelAndView("error/500");
            }
            
            try {
                LOGGER.info("Updating office info for medic ID: {} - Address: {}, City: {}, Country: {}, PostalCode: {}", 
                           roleId, form.getAddress(), form.getCity(), form.getCountry(), form.getPostalCode());
                
                medicService.update(roleId, null, null, form.getAddress(), form.getCity(), form.getPostalCode(), form.getCountry());
                
                LOGGER.info("Office info updated successfully for medic ID: {}", roleId);
                redirectAttributes.addFlashAttribute("successMessageCode", "officeinfo.update.success");
            } catch (Exception e) {
                LOGGER.error("Error updating office info for medic ID {}: {}", roleId, e.getMessage(), e);
                redirectAttributes.addFlashAttribute("error", "Error updating office information");
            }
        } else {
            LOGGER.warn("Patient user {} attempted to submit medic office info form", pawUserDetails.getUsername());
        }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationForm(@ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.error("Authentication is null or invalid when accessing edit appointment duration form");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        LOGGER.info("User {} accessing edit appointment duration form, role: {}", 
                   pawUserDetails.getUsername(), isPatient ? "patient" : "medic");

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editAppointmentDuration");

        if (!isPatient) {
            if (roleId == null) {
                LOGGER.error("Medic role ID is null for user: {}", pawUserDetails.getUsername());
                return new ModelAndView("error/500");
            }
            
            try {
                Medic medic = medicService.findById(roleId);
                if (medic == null) {
                    LOGGER.warn("Medic not found for ID: {} when loading appointment duration form", roleId);
                    return new ModelAndView("redirect:/profile");
                }
                
                // Pre-populate form with existing data
                if (medic.getAppointmentDuration() != null) {
                    form.setAppointmentDuration(medic.getAppointmentDuration());
                    LOGGER.info("Pre-populated appointment duration form for medic ID: {} with duration: {}", 
                               roleId, medic.getAppointmentDuration());
                } else {
                    LOGGER.info("No existing appointment duration found for medic ID: {}", roleId);
                }
                
                mav.addObject("medic", medic);
                mav.addObject("appointmentDurationForm", form);
            } catch (Exception e) {
                LOGGER.error("Error loading appointment duration form for medic ID {}: {}", roleId, e.getMessage(), e);
                return new ModelAndView("error/500");
            }
        } else {
            LOGGER.warn("Patient user {} attempted to access medic appointment duration form", pawUserDetails.getUsername());
        }

        return mav;
    }

    @PostMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationSubmit(@Valid @ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.error("Authentication is null or invalid when submitting appointment duration form");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        LOGGER.info("User {} submitting appointment duration form, role: {}", 
                   pawUserDetails.getUsername(), isPatient ? "patient" : "medic");

        if (errors.hasErrors()) {
            LOGGER.warn("Appointment duration form validation errors for medic ID {}: {}", roleId, errors.getAllErrors());
            return editAppointmentDurationForm(form);
        }

        if (!isPatient) {
            if (roleId == null) {
                LOGGER.error("Medic role ID is null for user: {} when updating appointment duration", pawUserDetails.getUsername());
                return new ModelAndView("error/500");
            }
            
            try {
                LOGGER.info("Updating appointment duration for medic ID: {} to: {}", 
                           roleId, form.getAppointmentDuration());
                
                medicService.updateAppointmentDuration(roleId, form.getAppointmentDuration());
                
                LOGGER.info("Appointment duration updated successfully for medic ID: {}", roleId);
                redirectAttributes.addFlashAttribute("successMessageCode", "appointmentduration.update.success");
            } catch (Exception e) {
                LOGGER.error("Error updating appointment duration for medic ID {}: {}", roleId, e.getMessage(), e);
                redirectAttributes.addFlashAttribute("error", "Error updating appointment duration");
            }
        } else {
            LOGGER.warn("Patient user {} attempted to submit medic appointment duration form", pawUserDetails.getUsername());
        }

        return new ModelAndView("redirect:/profile");
    }

}