package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Collections;

@Controller
@RequestMapping("/")
public class HelloWorldController {

    private final UserService us;
    private final PatientService patientService;

    @Autowired
    public HelloWorldController(final UserService us, final PatientService patientService) {
        this.us = us;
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

    @GetMapping("/hello")
    public ModelAndView hello(
            @RequestParam(name = "name", required = false, defaultValue = "World") final String name) {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("name", name);
        return mav;
    }

    @RequestMapping("/users")
    public ModelAndView index(@RequestParam(value = "id", required = true) final UUID id) {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("user", us.findById(id));
        return mav;
    }

    @RequestMapping("/users/create")
    public ModelAndView create(@RequestParam(value = "email", required = true) final String email) {
        final CreateUserRequestDto userRequest = new CreateUserRequestDto(
                "1234567890",    // idNumber
                "John",          // firstName
                "Doe",           // lastName
                null,            // dateOfBirth - can be null for now
                email,           // email
                "1234567890",    // mobile
                "1234567890"     // passwordHash
        );
        final UserDto userDto = us.create(userRequest);
        return new ModelAndView("redirect:/users?id=" + userDto.getId());
    }



    // @RequestMapping("/")
    // public ModelAndView helloWorld() {
    // final ModelAndView mav = new ModelAndView("index");
    // mav.addObject("user", us.findById(1).get());
    // return mav;
    // }
}
