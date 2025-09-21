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

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/medicProfile");

        if (!isPatient) {
            LOGGER.debug("Showing profile page for medic with id {}", roleId);
            mav.addObject("medic", medicService.findById(roleId));
        } else {
            LOGGER.debug("Showing 404 page until we implement patient profile");
        }

        return mav;
    }

    @GetMapping("/edit-office-info")
    public ModelAndView editOfficeInfoForm(@ModelAttribute("officeInfoForm") final OfficeInfoForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editMedicProfile");

        if (!isPatient) {
            LOGGER.debug("Showing edit profile page for medic");
        } else {
            LOGGER.debug("Showing 404 page until we implement patient profile");
        }

        final Medic medic = medicService.findById(roleId);
        if (medic != null) {
            form.setAddress(medic.getAddress());
            form.setCity(medic.getCity());
            form.setCountry(medic.getCountry());
            form.setPostalCode(medic.getPostalCode());
        } else {
            LOGGER.debug("Medic with id {} not found, redirecting to profile page", roleId);
            return new ModelAndView("redirect:/profile");
        }

        mav.addObject("medic", medic);
        mav.addObject("officeInfoForm", form);

        return mav;
    }

    @PostMapping("/edit-office-info")
    public ModelAndView editOfficeInfoSubmit(@Valid @ModelAttribute("officeInfoForm") final OfficeInfoForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", roleId);
            return editOfficeInfoForm(form);
        }

        if (!isPatient) {
            LOGGER.debug("Submitting edit office info form for medic with id {}", roleId);
            medicService.update(roleId, null, null, form.getAddress(), form.getCity(), form.getPostalCode(), form.getCountry());
        } else {
            LOGGER.debug("Showing 404 page until we implement patient profile");
        }



        redirectAttributes.addFlashAttribute("successMessageCode", "officeinfo.update.success");
        LOGGER.info("Office info updated successfully for medic ID {}", roleId);

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationForm(@ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editAppointmentDuration");

        if (!isPatient) {
            LOGGER.debug("Showing edit appointment duration form for medic with id {}", roleId);
            Medic medic = medicService.findById(roleId);
            
            // Pre-populate form with existing data
            if (medic != null && medic.getAppointmentDuration() != null) {
                form.setAppointmentDuration(medic.getAppointmentDuration());
            }
            
            mav.addObject("medic", medic);
            mav.addObject("appointmentDurationForm", form);
        } else {
            LOGGER.debug("Showing 404 page until we implement patient profile");
        }

        return mav;
    }

    @PostMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationSubmit(@Valid @ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", roleId);
            return editAppointmentDurationForm(form);
        }

        if (!isPatient) {
            LOGGER.debug("Submitting edit appointment duration form for medic with id {}", roleId);
            medicService.updateAppointmentDuration(roleId, form.getAppointmentDuration());
        } else {
            LOGGER.debug("Showing 404 page until we implement patient profile");
        }

        redirectAttributes.addFlashAttribute("successMessageCode", "appointmentduration.update.success");
        LOGGER.info("Appointment duration updated successfully for medic ID {}", roleId);

        return new ModelAndView("redirect:/profile");
    }

}