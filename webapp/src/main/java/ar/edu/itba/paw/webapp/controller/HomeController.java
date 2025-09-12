package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.CreateFullMedicRequestDto;
import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ModelAndView index(
            @RequestParam(value = "q", required = false) final String searchQuery,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("name", "World");
        try {
            PaginatedResult<PatientDto> paginatedPatients;
            
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                final List<PatientDto> allPatients = patientService.findAll(null, null, null, null);
                List<PatientDto> filteredPatients = allPatients.stream()
                        .filter(p -> p.getFirstName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getLastName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getEmail().toLowerCase().contains(searchQuery.toLowerCase()))
                        .collect(Collectors.toList());
                
                int totalItems = filteredPatients.size();
                int totalPages = (int) Math.ceil((double) totalItems / size);
                int startIndex = (page - 1) * size;
                int endIndex = Math.min(startIndex + size, totalItems);
                
                List<PatientDto> pageItems = totalItems > 0 && startIndex < totalItems 
                    ? filteredPatients.subList(startIndex, endIndex) 
                    : Collections.emptyList();
                
                paginatedPatients = new PaginatedResult<>(pageItems, totalItems, size, page, totalPages);
            } else {
                paginatedPatients = patientService.findAllPaginated(null, null, null, null, page, size);
            }
            
            mav.addObject("paginatedResult", paginatedPatients);
            mav.addObject("patients", paginatedPatients.getItems());
            mav.addObject("searchQuery", searchQuery);
            
            mav.addObject("currentPage", paginatedPatients.getCurrentPage());
            mav.addObject("totalPages", paginatedPatients.getTotalPages());
            mav.addObject("totalItems", paginatedPatients.getTotalItems());
            mav.addObject("pageSize", paginatedPatients.getPageSize());
            mav.addObject("hasNext", paginatedPatients.hasNext());
            mav.addObject("hasPrevious", paginatedPatients.hasPrevious());
            
        } catch (Exception e) {
            mav.addObject("patients", Collections.emptyList());
        }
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

    @RequestMapping("/register")
    public ModelAndView registerForm(){
        return new ModelAndView("register");
    }

    @GetMapping("/register/patient")
    public ModelAndView createPatient(@ModelAttribute("patientForm") final PatientForm form) {
        return new ModelAndView("patient-form");
    }

    @PostMapping({ "/create", "/create/" })
    public ModelAndView createPatient(
            @Valid @ModelAttribute("patientForm") final PatientForm form, final BindingResult errors) {
        if(errors.hasErrors()) {
            return createPatient(form);
        }

        final CreateFullPatientRequestDto patientRequest = new CreateFullPatientRequestDto(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getCoverageName(),
                form.getCoveragePlan(),
                form.getAffiliateNumber()
        );

        patientService.createOrUpdatePatient(patientRequest);

        final ModelAndView mav = new ModelAndView("redirect:/");
        mav.addObject("success", "Patient created successfully");
        return mav;
    }

    @GetMapping("/create")
    public ModelAndView createMedic(@ModelAttribute("medicForm") final MedicForm form) {
        return new ModelAndView("medic-form");
    }

    @PostMapping("/create")
    public ModelAndView createMedic(
            @Valid @ModelAttribute("medicForm") final MedicForm form, final BindingResult errors) {
        if (errors.hasErrors()) {
            return createMedic(form);
        }

        final CreateFullMedicRequestDto medicRequest = new CreateFullMedicRequestDto(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLicenseNumber(),
                form.getSpecialty());

        medicService.createOrUpdateMedic(medicRequest);

        final ModelAndView mav = new ModelAndView("redirect:/");
        mav.addObject("success", "Medic created successfully");
        return mav;
    }



}