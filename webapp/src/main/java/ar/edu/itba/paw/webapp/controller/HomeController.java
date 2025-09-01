package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.PatientDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Collections;

@Controller
@RequestMapping("/")
public class HomeController {
    private final PatientService patientService;

    @Autowired
    public HomeController(final PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index(
            @RequestParam(value = "q", required = false) final String searchQuery) {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("name", "World");
        try {
            List<PatientDto> patients;
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                // Obtener todos los pacientes y filtrar por búsqueda
                final List<PatientDto> allPatients = patientService.findAll(null, null, null, null);
                patients = allPatients.stream()
                        .filter(p -> p.getFirstName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getLastName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getEmail().toLowerCase().contains(searchQuery.toLowerCase()))
                        .collect(Collectors.toList());
            } else {
                // Sin término de búsqueda, obtener todos los pacientes
                patients = patientService.findAll(null, null, null, null);
            }
            mav.addObject("patients", patients);
            mav.addObject("searchQuery", searchQuery);
        } catch (Exception e) {
            mav.addObject("patients", Collections.emptyList());
        }
        return mav;
    }
}