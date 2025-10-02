package ar.edu.itba.paw.webapp.controller;

import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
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
    public ProfileController(final MedicService medicService, final PatientService patientService, final UserService userService) {
        this.medicService = medicService;
        this.patientService = patientService;
        this.userService = userService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "profile/patientProfile" : "profile/medicProfile");

        if (isPatient) {
            LOGGER.debug("Showing profile page for patient with id {}", roleId);
            Patient patient = patientService.findById(roleId);
            mav.addObject("patient", patient);
        } else {
            LOGGER.debug("Showing profile page for medic with id {}", roleId);
            mav.addObject("medic", medicService.findById(roleId));
        }

        return mav;
    }

    @GetMapping("/edit-office-info")
    public ModelAndView editOfficeInfoForm(@ModelAttribute("officeInfoForm") final OfficeInfoForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editOfficeInfo");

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

    @GetMapping("/edit-patient-profile")
    public ModelAndView editPatientProfileForm(@ModelAttribute("patientProfileForm") final PatientProfileForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "profile/editPatientProfile" : "error/404");

        if (isPatient) {
            LOGGER.debug("Showing edit profile page for patient with id {}", roleId);
            Patient patient = patientService.findById(roleId);
            if (patient != null) {
                form.setFirstName(patient.getFirstName());
                form.setLastName(patient.getLastName());
                form.setEmail(patient.getEmail());
                form.setMobile(patient.getMobile());
                form.setCoverageName(patient.getCoverageName());
                form.setCoveragePlan(patient.getCoveragePlan());
                form.setAffiliateNumber(patient.getAffiliateNumber());
                
                mav.addObject("patient", patient);
                mav.addObject("patientProfileForm", form);
            } else {
                LOGGER.debug("Patient with id {} not found, redirecting to profile page", roleId);
                return new ModelAndView("redirect:/profile");
            }
        } else {
            LOGGER.debug("Showing 404 page - only patients can edit patient profile");
        }

        return mav;
    }

    @PostMapping("/edit-patient-profile")
    public ModelAndView editPatientProfileSubmit(@Valid @ModelAttribute("patientProfileForm") final PatientProfileForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for patient with id {}", roleId);
            return editPatientProfileForm(form);
        }

        if (isPatient) {
            try {
                LOGGER.debug("Submitting edit profile form for patient with id {}", roleId);
                
                Patient patient = patientService.findById(roleId);
                if (patient == null) {
                    redirectAttributes.addFlashAttribute("error", "Patient not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                User user = userService.findById(patient.getUser().getId());
                if (user == null) {
                    redirectAttributes.addFlashAttribute("error", "User not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                // Validate all unique fields
                boolean hasValidationErrors = false;
                
                // Validate email uniqueness
                if (validateUniqueField(user.getEmail(), form.getEmail(), "email", 
                    "email.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // Validate mobile uniqueness
                if (validateUniqueField(user.getMobile(), form.getMobile(), "mobile", 
                    "mobile.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editPatientProfile", patient, form);
                }
                
                userService.update(user.getId(), form.getFirstName(), form.getLastName(), 
                    user.getDateOfBirth(), form.getEmail(), form.getMobile());
                
                patientService.update(patient.getId(), form.getCoverageName(), 
                    form.getCoveragePlan(), form.getAffiliateNumber());
                
                redirectAttributes.addFlashAttribute("successMessageCode", "patientprofile.update.success");
                LOGGER.info("Patient profile updated successfully for patient ID {}", roleId);
                
            } catch (Exception e) {
                LOGGER.error("Error updating patient profile for ID {}: {}", roleId, e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
            }
        } else {
            LOGGER.debug("Showing 404 page - only patients can edit patient profile");
        }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-profile")
    public ModelAndView editMedicProfileForm(@ModelAttribute("medicProfileForm") final MedicProfileForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editMedicProfile");

        if (!isPatient) {
            LOGGER.debug("Showing edit profile page for medic with id {}", roleId);
            Medic medic = medicService.findById(roleId);
            if (medic != null) {
                form.setFirstName(medic.getFirstName());
                form.setLastName(medic.getLastName());
                form.setEmail(medic.getEmail());
                form.setMobile(medic.getMobile());
                form.setSpecialty(medic.getSpecialty());
                form.setLicenseNumber(medic.getLicenseNumber());
                form.setAddress(medic.getAddress());
                form.setCity(medic.getCity());
                form.setPostalCode(medic.getPostalCode());
                form.setCountry(medic.getCountry());
                form.setAppointmentDuration(medic.getAppointmentDuration().toString());
                
                mav.addObject("medic", medic);
                mav.addObject("medicProfileForm", form);
            } else {
                LOGGER.debug("Medic with id {} not found, redirecting to profile page", roleId);
                return new ModelAndView("redirect:/profile");
            }
        } else {
            LOGGER.debug("Showing 404 page - only medics can edit medic profile");
        }

        return mav;
    }

    @PostMapping("/edit-medic-profile")
    public ModelAndView editMedicProfileSubmit(@Valid @ModelAttribute("medicProfileForm") final MedicProfileForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", roleId);
            return editMedicProfileForm(form);
        }

        if (!isPatient) {
            try {
                LOGGER.debug("Submitting edit profile form for medic with id {}", roleId);
                
                Medic medic = medicService.findById(roleId);
                if (medic == null) {
                    redirectAttributes.addFlashAttribute("error", "Medic not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                User user = userService.findById(medic.getUser().getId());
                if (user == null) {
                    redirectAttributes.addFlashAttribute("error", "User not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                // Validate all unique fields
                boolean hasValidationErrors = false;
                
                // Validate email uniqueness
                if (validateUniqueField(user.getEmail(), form.getEmail(), "email", 
                    "email.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // Validate license number uniqueness
                if (validateUniqueLicenseNumber(medic.getLicenseNumber(), form.getLicenseNumber(), medic, errors)) {
                    hasValidationErrors = true;
                }
                
                // Validate mobile uniqueness
                if (validateUniqueField(user.getMobile(), form.getMobile(), "mobile", 
                    "mobile.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editMedicProfile", medic, form);
                }
                
                userService.update(user.getId(), form.getFirstName(), form.getLastName(), 
                    user.getDateOfBirth(), form.getEmail(), form.getMobile());
                
                medicService.update(medic.getId(), form.getLicenseNumber(), form.getSpecialty(), 
                    form.getAddress(), form.getCity(), form.getPostalCode(), form.getCountry());
                
                medicService.updateAppointmentDuration(medic.getId(), java.time.LocalTime.of(0, Integer.parseInt(form.getAppointmentDuration())));
                
                redirectAttributes.addFlashAttribute("successMessageCode", "medicprofile.update.success");
                LOGGER.info("Medic profile updated successfully for medic ID {}", roleId);
                
            } catch (Exception e) {
                LOGGER.error("Error updating medic profile for ID {}: {}", roleId, e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
            }
        } else {
            LOGGER.debug("Showing 404 page - only medics can edit medic profile");
        }

        return new ModelAndView("redirect:/profile");
    }

    @GetMapping("/edit-medic-personal")
    public ModelAndView editMedicPersonalForm(@ModelAttribute("medicPersonalForm") final MedicPersonalForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "error/404" : "profile/editMedicPersonal");

        if (!isPatient) {
            LOGGER.debug("Showing edit personal data page for medic with id {}", roleId);
            Medic medic = medicService.findById(roleId);
            if (medic != null) {
                form.setFirstName(medic.getFirstName());
                form.setLastName(medic.getLastName());
                form.setEmail(medic.getEmail());
                form.setMobile(medic.getMobile());
                form.setSpecialty(medic.getSpecialty());
                form.setLicenseNumber(medic.getLicenseNumber());
                
                mav.addObject("medic", medic);
                mav.addObject("medicPersonalForm", form);
            } else {
                LOGGER.debug("Medic with id {} not found, redirecting to profile page", roleId);
                return new ModelAndView("redirect:/profile");
            }
        } else {
            LOGGER.debug("Showing 404 page - only medics can edit medic personal data");
        }

        return mav;
    }

    @PostMapping("/edit-medic-personal")
    public ModelAndView editMedicPersonalSubmit(@Valid @ModelAttribute("medicPersonalForm") final MedicPersonalForm form,
                                   final BindingResult errors, final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        if (errors.hasErrors()) {
            LOGGER.debug("There were errors in the form submitted for medic with id {}", roleId);
            return editMedicPersonalForm(form);
        }

        if (!isPatient) {
            try {
                LOGGER.debug("Submitting edit personal data form for medic with id {}", roleId);
                
                Medic medic = medicService.findById(roleId);
                if (medic == null) {
                    redirectAttributes.addFlashAttribute("error", "Medic not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                User user = userService.findById(medic.getUser().getId());
                if (user == null) {
                    redirectAttributes.addFlashAttribute("error", "User not found");
                    return new ModelAndView("redirect:/profile");
                }
                
                // Validate all unique fields
                boolean hasValidationErrors = false;
                
                // Validate email uniqueness
                if (validateUniqueField(user.getEmail(), form.getEmail(), "email", 
                    "email.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // Validate license number uniqueness
                if (validateUniqueLicenseNumber(medic.getLicenseNumber(), form.getLicenseNumber(), medic, errors)) {
                    hasValidationErrors = true;
                }
                
                // Validate mobile uniqueness
                if (validateUniqueField(user.getMobile(), form.getMobile(), "mobile", 
                    "mobile.already.exists", errors, user)) {
                    hasValidationErrors = true;
                }
                
                // If there are validation errors, return the form with all errors
                if (hasValidationErrors) {
                    return createErrorModelAndView("profile/editMedicPersonal", medic, form);
                }
                
                userService.update(user.getId(), form.getFirstName(), form.getLastName(), 
                    user.getDateOfBirth(), form.getEmail(), form.getMobile());
                
                medicService.update(medic.getId(), form.getLicenseNumber(), form.getSpecialty(), 
                    medic.getAddress(), medic.getCity(), medic.getPostalCode(), medic.getCountry());
                
                redirectAttributes.addFlashAttribute("successMessageCode", "medicpersonal.update.success");
                LOGGER.info("Medic personal data updated successfully for medic ID {}", roleId);
                
            } catch (Exception e) {
                LOGGER.error("Error updating medic personal data for ID {}: {}", roleId, e.getMessage());
                redirectAttributes.addFlashAttribute("error", "Error updating personal data: " + e.getMessage());
            }
        } else {
            LOGGER.debug("Showing 404 page - only medics can edit medic personal data");
        }

        return new ModelAndView("redirect:/profile");
    }

    /**
     * Validates if a field value is unique and adds error to the errors object if not.
     * 
     * @param currentValue The current value of the field
     * @param newValue The new value to validate
     * @param fieldName The name of the field for error reporting
     * @param errorCode The error code for internationalization
     * @param errors The binding result errors object
     * @param user The user object for validation
     * @return true if validation fails (field is not unique), false if validation passes
     */
    private boolean validateUniqueField(String currentValue, String newValue, String fieldName, 
                                      String errorCode, Errors errors, User user) {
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
     * Validates if a license number is unique for a medic and adds error to the errors object if not.
     * 
     * @param currentValue The current license number
     * @param newValue The new license number to validate
     * @param medic The medic object
     * @param errors The binding result errors object
     * @return true if validation fails (license number is not unique), false if validation passes
     */
    private boolean validateUniqueLicenseNumber(String currentValue, String newValue, Medic medic, Errors errors) {
        if (!currentValue.equals(newValue)) {
            if (medicService.isLicenseNumberInUse(newValue, medic.getId())) {
                errors.rejectValue("licenseNumber", "licenseNumber.already.exists", "This license number is already in use");
                return true;
            }
        }
        return false;
    }

    /**
     * Creates an error ModelAndView with the appropriate objects for the given entity and form.
     * 
     * @param viewName The view name to return
     * @param entity The entity object (Patient or Medic)
     * @param form The form object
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