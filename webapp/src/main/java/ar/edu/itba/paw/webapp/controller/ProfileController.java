package ar.edu.itba.paw.webapp.controller;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.webapp.form.OfficeInfoForm;
import ar.edu.itba.paw.webapp.form.AppointmentDurationForm;
import ar.edu.itba.paw.webapp.form.PatientProfileForm;
import ar.edu.itba.paw.webapp.form.MedicProfileForm;
import ar.edu.itba.paw.webapp.form.MedicPersonalForm;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final static Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ProfileController.class);

    private final ProfileService profileService;
    private final MedicService medicService;

    @Autowired
    public ProfileController(final ProfileService profileService, final MedicService medicService) {
        this.profileService = profileService;
        this.medicService = medicService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getProfile(
            @ModelAttribute("isPatient") boolean isPatient,
            @ModelAttribute("Medic") Medic currentMedic,
            @ModelAttribute("Patient") Patient currentPatient,
            @ModelAttribute("RoleId") UUID roleId) {
        String userEmail = "unknown";

        if (isPatient && currentPatient != null) {
            userEmail = currentPatient.getEmail();
        } else if (!isPatient && currentMedic != null) {
            userEmail = currentMedic.getEmail();
        }

        LOGGER.info("User {} accessing profile page, role: {}, roleId: {}",
                userEmail, isPatient ? "patient" : "medic", roleId);

        final ModelAndView mav = new ModelAndView(isPatient ? "profile/patientProfile" : "profile/medicProfile");

        if (isPatient) {
            LOGGER.debug("Showing profile page for patient with id {}", currentPatient.getId());
            mav.addObject("patient", currentPatient);
        } else {
            LOGGER.debug("Showing profile page for medic with id {}", currentMedic.getId());
            mav.addObject("medic", currentMedic);
        }

        return mav;
    }

    @GetMapping("/edit-office-info")
    public ModelAndView editOfficeInfoForm(@ModelAttribute("officeInfoForm") final OfficeInfoForm form,
            @ModelAttribute("Medic") Medic currentMedic) {

        final ModelAndView mav = new ModelAndView("profile/editOfficeInfo");

        form.setAddress(currentMedic.getAddress());
        form.setCity(currentMedic.getCity());
        form.setCountry(currentMedic.getCountry());
        form.setPostalCode(currentMedic.getPostalCode());

        LOGGER.info("Successfully loaded office info form for medic: {}", currentMedic.getEmail());
        mav.addObject("medic", currentMedic);
        mav.addObject("officeInfoForm", form);

        return mav;
    }

    @PostMapping("/edit-office-info")
    public ModelAndView editOfficeInfoSubmit(@Valid @ModelAttribute("officeInfoForm") final OfficeInfoForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes,
            @ModelAttribute("Medic") Medic currentMedic) {

        LOGGER.info("User {} submitting office info form",
                currentMedic.getEmail());

        if (errors.hasErrors()) {
            LOGGER.warn("Office info form validation errors for medic {}: {}", currentMedic.getEmail(),
                    errors.getAllErrors());
            return editOfficeInfoForm(form, currentMedic);
        }

        LOGGER.debug("Submitting edit office info form for medic {}", currentMedic.getEmail());
        medicService.update(currentMedic.getId(), null, null, form.getAddress(), form.getCity(), form.getPostalCode(),
                form.getCountry());

        redirectAttributes.addFlashAttribute("successMessageCode", "officeinfo.update.success");
        LOGGER.info("Office info updated successfully for medic {}", currentMedic.getEmail());

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationForm(
            @ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form,
            @ModelAttribute("Medic") Medic currentMedic) {

        LOGGER.info("User {} accessing edit appointment duration form",
                currentMedic.getEmail());

        final ModelAndView mav = new ModelAndView("profile/editAppointmentDuration");

        LOGGER.debug("Showing edit appointment duration form for medic {}", currentMedic.getEmail());

        // Pre-populate form with existing data
        if (currentMedic.getAppointmentDuration() != null) {
            form.setDuration(currentMedic.getAppointmentDuration());
        }

        mav.addObject("medic", currentMedic);
        mav.addObject("appointmentDurationForm", form);

        return mav;
    }

    @PostMapping("/edit-appointment-duration")
    public ModelAndView editAppointmentDurationSubmit(
            @Valid @ModelAttribute("appointmentDurationForm") final AppointmentDurationForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes,
            @ModelAttribute("Medic") Medic currentMedic) {

        LOGGER.info("User {} submitting appointment duration form",
                currentMedic.getEmail());

        if (errors.hasErrors()) {
            LOGGER.warn("Appointment duration form validation errors for medic {}: {}", currentMedic.getEmail(),
                    errors.getAllErrors());
            return editAppointmentDurationForm(form, currentMedic);
        }

        LOGGER.info("Updating appointment duration for medic ID: {} to: {}",
                currentMedic.getId(), form.getDuration());

        medicService.updateAppointmentDuration(currentMedic.getId(), form.getDuration());

        LOGGER.info("Appointment duration updated successfully for medic ID: {}", currentMedic.getId());
        redirectAttributes.addFlashAttribute("successMessageCode", "appointmentduration.update.success");

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-patient-profile")
    public ModelAndView editPatientProfileForm(@ModelAttribute("patientProfileForm") final PatientProfileForm form,
            @ModelAttribute("Patient") Patient currentPatient) {

        final ModelAndView mav = new ModelAndView("profile/editPatientProfile");

        LOGGER.debug("Showing edit profile page for patient with id {}", currentPatient.getId());
        form.setFirstName(currentPatient.getFirstName());
        form.setLastName(currentPatient.getLastName());
        form.setEmail(currentPatient.getEmail());
        form.setMobile(currentPatient.getMobile());
        form.setCoverageName(currentPatient.getCoverageName());
        form.setCoveragePlan(currentPatient.getCoveragePlan());
        form.setAffiliateNumber(currentPatient.getAffiliateNumber());

        // Safe access to user locale
        if (currentPatient.getUser() != null && currentPatient.getUser().getLocale() != null) {
            form.setLocale(currentPatient.getUser().getLocale());
        }

        mav.addObject("patient", currentPatient);
        mav.addObject("patientProfileForm", form);

        return mav;
    }

    @PostMapping("/edit-patient-profile")
    public ModelAndView editPatientProfileSubmit(
            @Valid @ModelAttribute("patientProfileForm") final PatientProfileForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes, HttpServletRequest request,
            @ModelAttribute("Patient") Patient currentPatient,
            @ModelAttribute("User") User currentUser) {

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for patient with id {}", currentPatient.getId());
            return editPatientProfileForm(form, currentPatient);
        }

        LOGGER.debug("Submitting edit profile form for patient with id {}", currentPatient.getId());

        profileService.updatePatientProfile(
                currentPatient.getId(),
                currentUser.getId(),
                form.getFirstName(),
                form.getLastName(),
                currentUser.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLocale(),
                form.getCoverageName(),
                form.getCoveragePlan(),
                form.getAffiliateNumber());

        redirectAttributes.addFlashAttribute("successMessageCode", "patientprofile.update.success");
        LOGGER.info("Patient profile updated successfully for patient ID {}", currentPatient.getId());

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-profile")
    public ModelAndView editMedicProfileForm(@ModelAttribute("medicProfileForm") final MedicProfileForm form,
            @ModelAttribute("Medic") Medic currentMedic) {

        final ModelAndView mav = new ModelAndView("profile/editMedicProfile");

        form.setFirstName(currentMedic.getFirstName());
        form.setLastName(currentMedic.getLastName());
        form.setEmail(currentMedic.getEmail());
        form.setMobile(currentMedic.getMobile());
        form.setSpecialty(currentMedic.getSpecialty());
        form.setLicenseNumber(currentMedic.getLicenseNumber());
        form.setAddress(currentMedic.getAddress());
        form.setCity(currentMedic.getCity());
        form.setPostalCode(currentMedic.getPostalCode());
        form.setCountry(currentMedic.getCountry());

        // Safe access to appointment duration
        if (currentMedic.getAppointmentDuration() != null) {
            form.setAppointmentDuration(currentMedic.getAppointmentDuration().toString());
        }

        // Safe access to user locale
        if (currentMedic.getUser() != null && currentMedic.getUser().getLocale() != null) {
            form.setLocale(currentMedic.getUser().getLocale());
        }

        mav.addObject("medic", currentMedic);
        mav.addObject("medicProfileForm", form);

        return mav;
    }

    @PostMapping("/edit-medic-profile")
    public ModelAndView editMedicProfileSubmit(@Valid @ModelAttribute("medicProfileForm") final MedicProfileForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes, HttpServletRequest request,
            @ModelAttribute("Medic") Medic currentMedic,
            @ModelAttribute("User") User currentUser) {

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", currentMedic.getId());
            return editMedicProfileForm(form, currentMedic);
        }

        LOGGER.debug("Submitting edit profile form for medic with id {}", currentMedic.getId());

        profileService.updateMedicProfile(
                currentMedic.getId(),
                currentUser.getId(),
                form.getFirstName(),
                form.getLastName(),
                currentUser.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLocale(),
                form.getLicenseNumber(),
                form.getSpecialty(),
                form.getAddress(),
                form.getCity(),
                form.getPostalCode(),
                form.getCountry(),
                java.time.LocalTime.of(0, Integer.parseInt(form.getAppointmentDuration())));

        redirectAttributes.addFlashAttribute("successMessageCode", "medicprofile.update.success");
        LOGGER.info("Medic profile updated successfully for medic ID {}", currentMedic.getId());

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-personal")
    public ModelAndView editMedicPersonalForm(@ModelAttribute("medicPersonalForm") final MedicPersonalForm form,
            @ModelAttribute("Medic") Medic currentMedic) {

        final ModelAndView mav = new ModelAndView("profile/editMedicPersonal");

        LOGGER.debug("Showing edit personal data page for medic with id {}", currentMedic.getId());
        form.setFirstName(currentMedic.getFirstName());
        form.setLastName(currentMedic.getLastName());
        form.setEmail(currentMedic.getEmail());
        form.setMobile(currentMedic.getMobile());
        form.setSpecialty(currentMedic.getSpecialty());
        form.setLicenseNumber(currentMedic.getLicenseNumber());

        // Safe access to user locale
        if (currentMedic.getUser() != null && currentMedic.getUser().getLocale() != null) {
            form.setLocale(currentMedic.getUser().getLocale());
        }

        mav.addObject("medic", currentMedic);
        mav.addObject("medicPersonalForm", form);

        return mav;
    }

    @PostMapping("/edit-medic-personal")
    public ModelAndView editMedicPersonalSubmit(
            @Valid @ModelAttribute("medicPersonalForm") final MedicPersonalForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes, HttpServletRequest request,
            @ModelAttribute("Medic") Medic currentMedic,
            @ModelAttribute("User") User currentUser) {

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", currentMedic.getId());
            return editMedicPersonalForm(form, currentMedic);
        }

        LOGGER.debug("Submitting edit personal data form for medic with id {}", currentMedic.getId());

        profileService.updateMedicProfile(
                currentMedic.getId(),
                currentUser.getId(),
                form.getFirstName(),
                form.getLastName(),
                currentUser.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLocale(),
                form.getLicenseNumber(),
                form.getSpecialty(),
                currentMedic.getAddress(),
                currentMedic.getCity(),
                currentMedic.getPostalCode(),
                currentMedic.getCountry(),
                null // No update appointment duration in personal form
        );

        redirectAttributes.addFlashAttribute("successMessageCode", "medicpersonal.update.success");
        LOGGER.info("Medic personal data updated successfully for medic ID {}", currentMedic.getId());

        return new ModelAndView("redirect:/profile");
    }

}