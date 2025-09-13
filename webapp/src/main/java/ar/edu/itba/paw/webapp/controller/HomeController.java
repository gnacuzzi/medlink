package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Collections;

@Controller
@RequestMapping("/")
public class HomeController {
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public HomeController(final PatientService patientService, final MedicService medicService) {
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index() {
        final ModelAndView mav = new ModelAndView("index");
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isPatient = false;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            isPatient = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
        }
        
        mav.addObject("isPatient", isPatient);
        return mav;
    }
    
    @GetMapping("/{path:[^.]*}")
    public ModelAndView handleInvalidPath(@PathVariable String path) {
        throw new PageNotFoundException();
    }

    @GetMapping("/{section:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidTwoLevelPath(@PathVariable String section, @PathVariable String path) {
        throw new PageNotFoundException();
    }

    @GetMapping("/{level1:[a-zA-Z]+}/{level2:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidThreeLevelPath(@PathVariable String level1, @PathVariable String level2, @PathVariable String path) {
        throw new PageNotFoundException();
    }

    @RequestMapping("/login")
    public ModelAndView loginForm(){
        return new ModelAndView("login");
    }


    @GetMapping("/register/patient")
    public ModelAndView createPatient(@ModelAttribute("patientForm") final PatientForm form) {
        return new ModelAndView("patient-form");
    }

    @PostMapping("/register/patient")
    public ModelAndView createPatient(
            @Valid @ModelAttribute("patientForm") final PatientForm form, final BindingResult errors) {
        if(errors.hasErrors()) {
            return createPatient(form);
        }

        patientService.createOrUpdatePatient(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getCoverageName(),
                form.getCoveragePlan(),
                form.getAffiliateNumber(),
                form.getPassword()
        );

        final ModelAndView mav = new ModelAndView("redirect:/login");
        mav.addObject("success", "Patient created successfully");
        return mav;
    }

    @GetMapping("/register/medic")
    public ModelAndView createMedic(@ModelAttribute("medicForm") final MedicForm form) {
        return new ModelAndView("medic-form");
    }

    @PostMapping("/register/medic")
    public ModelAndView createMedic(
            @Valid @ModelAttribute("medicForm") final MedicForm form, final BindingResult errors) {
        if (errors.hasErrors()) {
            return createMedic(form);
        }

        medicService.createOrUpdateMedic(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLicenseNumber(),
                form.getSpecialty(),
                form.getPassword()
        );

        final ModelAndView mav = new ModelAndView("redirect:/login");
        mav.addObject("success", "Medic created successfully");
        return mav;
    }



}