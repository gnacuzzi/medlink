package ar.edu.itba.paw.webapp.controller;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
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

    private final MedicService medicService;
    private final PatientService patientService;
    private final UserService userService;

    @Autowired
    public ProfileController(final MedicService medicService, final PatientService patientService,
            final UserService userService) {
        this.medicService = medicService;
        this.patientService = patientService;
        this.userService = userService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getProfile(
        @ModelAttribute("isPatient") boolean isPatient,
        @ModelAttribute("Medic") Medic currentMedic,
        @ModelAttribute("Patient") Patient currentPatient,
        @ModelAttribute("RoleId") UUID roleId
    ) {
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
            if (currentPatient == null) {
                LOGGER.error("Patient object is null when accessing patient profile");
                return new ModelAndView("error/500");
            }
            LOGGER.debug("Showing profile page for patient with id {}", currentPatient.getId());
            mav.addObject("patient", currentPatient);
        } else {
            if (currentMedic == null) {
                LOGGER.error("Medic object is null when accessing medic profile");
                return new ModelAndView("error/500");
            }
            LOGGER.debug("Showing profile page for medic with id {}", currentMedic.getId());
            mav.addObject("medic", currentMedic);
        }

        return mav;
    }

    @GetMapping("/edit-office-info")
    public ModelAndView editOfficeInfoForm(@ModelAttribute("officeInfoForm") final OfficeInfoForm form,
        @ModelAttribute("Medic") Medic currentMedic
    ) {

        final ModelAndView mav = new ModelAndView("profile/editOfficeInfo");
            
        try {
            if (currentMedic != null) {
                form.setAddress(currentMedic.getAddress());
                form.setCity(currentMedic.getCity());
                form.setCountry(currentMedic.getCountry());
                form.setPostalCode(currentMedic.getPostalCode());

                LOGGER.info("Successfully loaded office info form for medic: {}", currentMedic.getEmail());
                mav.addObject("medic", currentMedic);
                mav.addObject("officeInfoForm", form);
            } else {
                LOGGER.warn("Medic object is null when loading office info form, redirecting to profile");
                return new ModelAndView("redirect:/profile");
            }
        } catch (Exception e) {
            String medicId = (currentMedic != null) ? currentMedic.getId().toString() : "null";
            LOGGER.error("Error loading office info form for medic ID {}: {}", medicId, e.getMessage(), e);
            return new ModelAndView("error/500");
        }

        return mav;
    }

    @PostMapping("/edit-office-info")
    public ModelAndView editOfficeInfoSubmit(@Valid @ModelAttribute("officeInfoForm") final OfficeInfoForm form,
            final BindingResult errors, final RedirectAttributes redirectAttributes,
            @ModelAttribute("Medic") Medic currentMedic
            ) {

        if (currentMedic == null) {
            LOGGER.error("Medic object is null when submitting office info form");
            redirectAttributes.addFlashAttribute("error", "Medic not found");
            return new ModelAndView("redirect:/profile");
        }

        LOGGER.info("User {} submitting office info form", 
                   currentMedic.getEmail());

        if (errors.hasErrors()) {
            LOGGER.warn("Office info form validation errors for medic {}: {}", currentMedic.getEmail(), errors.getAllErrors());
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
            @ModelAttribute("Medic") Medic currentMedic
    ) {

        if (currentMedic == null) {
            LOGGER.error("Medic object is null when accessing edit appointment duration form");
            return new ModelAndView("redirect:/profile");
        }

        LOGGER.info("User {} accessing edit appointment duration form", 
                   currentMedic.getEmail());

        final ModelAndView mav = new ModelAndView("profile/editAppointmentDuration");

        LOGGER.debug("Showing edit appointment duration form for medic {}", currentMedic.getEmail());

        // Pre-populate form with existing data
        if (currentMedic.getAppointmentDuration() != null) {
            form.setAppointmentDuration(currentMedic.getAppointmentDuration());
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

        if (currentMedic == null) {
            LOGGER.error("Medic object is null when submitting appointment duration form");
            redirectAttributes.addFlashAttribute("error", "Medic not found");
            return new ModelAndView("redirect:/profile");
        }

        LOGGER.info("User {} submitting appointment duration form", 
                   currentMedic.getEmail());

        if (errors.hasErrors()) {
            LOGGER.warn("Appointment duration form validation errors for medic {}: {}", currentMedic.getEmail(), errors.getAllErrors());
            return editAppointmentDurationForm(form, currentMedic);
        }

        try {
            LOGGER.info("Updating appointment duration for medic ID: {} to: {}", 
                        currentMedic.getId(), form.getAppointmentDuration());

            medicService.updateAppointmentDuration(currentMedic.getId(), form.getAppointmentDuration());

            LOGGER.info("Appointment duration updated successfully for medic ID: {}", currentMedic.getId());
            redirectAttributes.addFlashAttribute("successMessageCode", "appointmentduration.update.success");
        } catch (Exception e) {
            LOGGER.error("Error updating appointment duration for medic ID {}: {}", currentMedic.getId(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error updating appointment duration");
        }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-patient-profile")
    public ModelAndView editPatientProfileForm(@ModelAttribute("patientProfileForm") final PatientProfileForm form,
    @ModelAttribute("Patient") Patient currentPatient) {

        if (currentPatient == null) {
            LOGGER.error("Patient object is null when accessing edit patient profile form");
            return new ModelAndView("redirect:/profile");
        }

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
            @ModelAttribute("User") User currentUser
            ) {

        if (currentPatient == null) {
            LOGGER.error("Patient object is null when submitting patient profile form");
            redirectAttributes.addFlashAttribute("error", "Patient not found");
            return new ModelAndView("redirect:/profile");
        }

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for patient with id {}", currentPatient.getId());
            return editPatientProfileForm(form, currentPatient);
        }

            try {
                LOGGER.debug("Submitting edit profile form for patient with id {}", currentPatient.getId());

                if (currentUser == null) {
                    LOGGER.error("User object is null for patient ID: {}", currentPatient.getId());
                    redirectAttributes.addFlashAttribute("error", "User not found");
                    return new ModelAndView("redirect:/profile");
                }

                // Validate all unique fields
                boolean hasValidationErrors = false;

                // Validate email uniqueness
                if (validateUniqueField(currentUser.getEmail(), form.getEmail(), "email",
                        "email.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // Validate mobile uniqueness
                if (validateUniqueField(currentUser.getMobile(), form.getMobile(), "mobile",
                        "mobile.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editPatientProfile", currentPatient, form);
                }

                userService.update(currentUser.getId(), form.getFirstName(), form.getLastName(),
                        currentUser.getDateOfBirth(), form.getEmail(), form.getMobile(), form.getLocale());

                patientService.update(currentPatient.getId(), form.getCoverageName(),
                        form.getCoveragePlan(), form.getAffiliateNumber());

                redirectAttributes.addFlashAttribute("successMessageCode", "patientprofile.update.success");
                LOGGER.info("Patient profile updated successfully for patient ID {}", currentPatient.getId());

            } catch (Exception e) {
                LOGGER.error("Error updating patient profile for ID {}: {}", currentPatient.getId(), e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
            }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-profile")
    public ModelAndView editMedicProfileForm(@ModelAttribute("medicProfileForm") final MedicProfileForm form,
            @ModelAttribute("Medic") Medic currentMedic) {
        
        if (currentMedic == null) {
            LOGGER.error("Medic object is null when accessing edit medic profile form");
            return new ModelAndView("redirect:/profile");
        }
        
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
            @ModelAttribute("User") User currentUser
            ) {

        if (currentMedic == null) {
            LOGGER.error("Medic object is null when submitting medic profile form");
            redirectAttributes.addFlashAttribute("error", "Medic not found");
            return new ModelAndView("redirect:/profile");
        }

        if (currentUser == null) {
            LOGGER.error("User object is null for medic ID: {}", currentMedic.getId());
            redirectAttributes.addFlashAttribute("error", "User not found");
            return new ModelAndView("redirect:/profile");
        }

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", currentMedic.getId());
            return editMedicProfileForm(form, currentMedic);
        }

        LOGGER.debug("Submitting edit profile form for medic with id {}", currentMedic.getId());

            try {
                
                // Validate all unique fields
                boolean hasValidationErrors = false;

                // Validate email uniqueness
                if (validateUniqueField(currentUser.getEmail(), form.getEmail(), "email",
                        "email.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // Validate license number uniqueness
                if (validateUniqueLicenseNumber(currentMedic.getLicenseNumber(), form.getLicenseNumber(), currentMedic, errors)) {
                    hasValidationErrors = true;
                }

                // Validate mobile uniqueness
                if (validateUniqueField(currentUser.getMobile(), form.getMobile(), "mobile",
                        "mobile.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editMedicProfile", currentMedic, form);
                }

                userService.update(currentUser.getId(), form.getFirstName(), form.getLastName(),
                        currentUser.getDateOfBirth(), form.getEmail(), form.getMobile(), form.getLocale());

                medicService.update(currentMedic.getId(), form.getLicenseNumber(), form.getSpecialty(),
                        form.getAddress(), form.getCity(), form.getPostalCode(), form.getCountry());

                medicService.updateAppointmentDuration(currentMedic.getId(),
                        java.time.LocalTime.of(0, Integer.parseInt(form.getAppointmentDuration())));

                redirectAttributes.addFlashAttribute("successMessageCode", "medicprofile.update.success");
                LOGGER.info("Medic profile updated successfully for medic ID {}", currentMedic.getId());

            } catch (Exception e) {
                LOGGER.error("Error updating medic profile for ID {}: {}", currentMedic.getId(), e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
            }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-personal")
    public ModelAndView editMedicPersonalForm(@ModelAttribute("medicPersonalForm") final MedicPersonalForm form,
        @ModelAttribute("Medic") Medic currentMedic
    ) {
        
        if (currentMedic == null) {
            LOGGER.error("Medic object is null when accessing edit medic personal form");
            return new ModelAndView("redirect:/profile");
        }
        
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
            @ModelAttribute("User") User currentUser
            ) {

        if (currentMedic == null) {
            LOGGER.error("Medic object is null when submitting medic personal form");
            redirectAttributes.addFlashAttribute("error", "Medic not found");
            return new ModelAndView("redirect:/profile");
        }

        if (currentUser == null) {
            LOGGER.error("User object is null for medic ID: {}", currentMedic.getId());
            redirectAttributes.addFlashAttribute("error", "User not found");
            return new ModelAndView("redirect:/profile");
        }
        
        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", currentMedic.getId());
            return editMedicPersonalForm(form, currentMedic);
        }

            try {
                LOGGER.debug("Submitting edit personal data form for medic with id {}", currentMedic.getId());
                // Validate all unique fields
                boolean hasValidationErrors = false;

                // Validate email uniqueness
                if (validateUniqueField(currentUser.getEmail(), form.getEmail(), "email",
                        "email.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // Validate license number uniqueness
                if (validateUniqueLicenseNumber(currentMedic.getLicenseNumber(), form.getLicenseNumber(), currentMedic, errors)) {
                    hasValidationErrors = true;
                }

                // Validate mobile uniqueness
                if (validateUniqueField(currentUser.getMobile(), form.getMobile(), "mobile",
                        "mobile.already.exists", errors, currentUser)) {
                    hasValidationErrors = true;
                }

                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editMedicPersonal", currentMedic, form);
                }

                userService.update(currentUser.getId(), form.getFirstName(), form.getLastName(),
                        currentUser.getDateOfBirth(), form.getEmail(), form.getMobile(), form.getLocale());

                medicService.update(currentMedic.getId(), form.getLicenseNumber(), form.getSpecialty(),
                        currentMedic.getAddress(), currentMedic.getCity(), currentMedic.getPostalCode(), currentMedic.getCountry());

                redirectAttributes.addFlashAttribute("successMessageCode", "medicpersonal.update.success");
                LOGGER.info("Medic personal data updated successfully for medic ID {}", currentMedic.getId());

            } catch (Exception e) {
                LOGGER.error("Error updating medic personal data for ID {}: {}", currentMedic.getId(), e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating personal data: " + e.getMessage());
            }

        return new ModelAndView("redirect:/profile");
    }

    /**
     * Validates if a field value is unique and adds error to the errors object if
     * not.
     * 
     * @param currentValue The current value of the field
     * @param newValue     The new value to validate
     * @param fieldName    The name of the field for error reporting
     * @param errorCode    The error code for internationalization
     * @param errors       The binding result errors object
     * @param user         The user object for validation
     * @return true if validation fails (field is not unique), false if validation
     *         passes
     */
    private boolean validateUniqueField(String currentValue, String newValue, String fieldName,
            String errorCode, Errors errors, User user) {
        
        // Null safety checks
        if (user == null) {
            LOGGER.error("User object is null during field validation for: {}", fieldName);
            errors.rejectValue(fieldName, "user.not.found", "User not found");
            return true;
        }
        
        if (currentValue == null) {
            currentValue = "";
        }
        
        if (newValue == null) {
            newValue = "";
        }
        
        if (!currentValue.equals(newValue)) {
            boolean isInUse = false;

            switch (fieldName) {
                case "email":
                    isInUse = userService.isEmailInUse(newValue, user.getId());
                    break;
                case "mobile":
                    isInUse = userService.isMobileInUse(newValue, user.getId());
                    break;
                default:
                    LOGGER.warn("Unknown field name for validation: {}", fieldName);
                    return false;
            }

            if (isInUse) {
                errors.rejectValue(fieldName, errorCode, "This " + fieldName + " is already in use");
                return true;
            }
        }
        return false;
    }

    /**
     * Validates if a license number is unique for a medic and adds error to the
     * errors object if not.
     * 
     * @param currentValue The current license number
     * @param newValue     The new license number to validate
     * @param medic        The medic object
     * @param errors       The binding result errors object
     * @return true if validation fails (license number is not unique), false if
     *         validation passes
     */
    private boolean validateUniqueLicenseNumber(String currentValue, String newValue, Medic medic, Errors errors) {
        
        // Null safety checks
        if (medic == null) {
            LOGGER.error("Medic object is null during license number validation");
            errors.rejectValue("licenseNumber", "medic.not.found", "Medic not found");
            return true;
        }
        
        if (currentValue == null) {
            currentValue = "";
        }
        
        if (newValue == null) {
            newValue = "";
        }
        
        if (!currentValue.equals(newValue)) {
            if (medicService.isLicenseNumberInUse(newValue, medic.getId())) {
                errors.rejectValue("licenseNumber", "licenseNumber.already.exists",
                        "This license number is already in use");
                return true;
            }
        }
        return false;
    }

    /**
     * Creates an error ModelAndView with the appropriate objects for the given
     * entity and form.
     * 
     * @param viewName The view name to return
     * @param entity   The entity object (Patient or Medic)
     * @param form     The form object
     * @return ModelAndView configured with the appropriate objects
     */
    private ModelAndView createErrorModelAndView(String viewName, Object entity, Object form) {
        final ModelAndView errorMav = new ModelAndView(viewName);

        if (entity instanceof Patient) {
            errorMav.addObject("patient", entity);
            errorMav.addObject("patientProfileForm", form);
        } else if (entity instanceof Medic) {
            errorMav.addObject("medic", entity);
            if (form.getClass().getSimpleName().contains("Profile")) {
                errorMav.addObject("medicProfileForm", form);
            } else {
                errorMav.addObject("medicPersonalForm", form);
            }
        }

        return errorMav;
    }

}