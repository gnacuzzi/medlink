package ar.edu.itba.paw.webapp.controller;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.beans.factory.annotation.Autowired;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;

@ControllerAdvice
public class GlobalModel {

    @Autowired
    private UserService userService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private MedicService medicService;

    @ModelAttribute("isPatient")
    public Boolean isPatient() {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() &&
                auth.getAuthorities().stream().anyMatch(a -> "ROLE_PATIENT".equals(a.getAuthority()));
    }

    @ModelAttribute("isMedic")
    public Boolean isMedic() {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() &&
                auth.getAuthorities().stream().anyMatch(a -> "ROLE_MEDIC".equals(a.getAuthority()));
    }

    // @ModelAttribute("currentAuth")
    // public Authentication getCurrentAuth() {
    //     return SecurityContextHolder.getContext().getAuthentication();
    // }

    // @ModelAttribute("currentUsername")
    // public String getCurrentUsername() {
    //     final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    //     return auth != null && auth.isAuthenticated() ? auth.getName() : null;
    // }

    @ModelAttribute("User")
    public Optional<User> getUser() {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            final String username = auth.getName();
            // Use UserService to fetch the full User by email
            User user = userService.findAll(username, null, null).stream().findFirst().orElse(null);
            return Optional.ofNullable(user);
        }
        return Optional.empty();
    }

    @ModelAttribute("Patient")
    public Patient getCurrentPatient() {
        final Optional<User> userOpt = getUser();
        if (userOpt.isPresent()) {
            final User user = userOpt.get();
            if (user.getId() != null) {
                return patientService.findByUserId(user.getId()).orElse(null);
            }
        }
        return null;
    }

    @ModelAttribute("Medic")
    public Medic getCurrentMedic() {
        final Optional<User> userOpt = getUser();
        if (userOpt.isPresent()) {
            final User user = userOpt.get();
            if (user.getId() != null) {
                return medicService.findByUserId(user.getId()).orElse(null);
            }
        }
        return null;
    }

    @ModelAttribute("RoleId")
    public UUID getCurrentRoleId() {
        final Optional<User> userOpt = getUser();
        if (userOpt.isPresent()) {
            final User user = userOpt.get();
            if (user.getId() != null) {
                if (isPatient()) {
                    Optional<Patient> patientOpt = patientService.findByUserId(user.getId());
                    return patientOpt.map(Patient::getId).orElse(null);
                } else {
                    Optional<Medic> medicOpt = medicService.findByUserId(user.getId());
                    return medicOpt.map(Medic::getId).orElse(null);
                }
            }
        }
        return null;
    }

}
