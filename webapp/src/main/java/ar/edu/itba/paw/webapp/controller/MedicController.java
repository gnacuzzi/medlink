package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/medics")
public class MedicController {

    private final MedicService medicService;

    @Autowired
    public MedicController(final MedicService medicService) {
        this.medicService = medicService;
    }

    // GET /medics
    @GetMapping({ "", "/" })
    public ModelAndView getMedics(
            @RequestParam(value = "specialty", required = false) final String specialty,
            @RequestParam(value = "licenseNumber", required = false) final String licenseNumber) {
        
        final ModelAndView mav = new ModelAndView("medics");
        
        List<Medic> medics = medicService.findMedicsWithFilters(specialty, licenseNumber);
        
        if (licenseNumber != null && !licenseNumber.trim().isEmpty() && medics.isEmpty()) {
            mav.addObject("error", "Medic not found with license number: " + licenseNumber);
        }
        
        mav.addObject("medics", medics);
        if (licenseNumber != null) mav.addObject("licenseNumber", licenseNumber);
        if (specialty != null) mav.addObject("specialty", specialty);
        
        return mav;
    }
    
    @GetMapping("/{id}")
    public ModelAndView getMedicById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("medic");
        final Medic medic = medicService.findById(id);
        if (medic == null) {
            mav.addObject("error", "Medic not found with id: " + id);
        } else {
            mav.addObject("medic", medic);
        }
        return mav;
    }
    
    @PostMapping({ "", "/" })
    public ModelAndView createMedic(
            @RequestParam(value = "email", required = false) final String email,
            @RequestParam(value = "licenseNumber", required = true) final String licenseNumber,
            @RequestParam(value = "specialty", required = true) final String specialty,
            @RequestParam(value = "idNumber", required = false) final String idNumber,
            @RequestParam(value = "firstName", required = false) final String firstName,
            @RequestParam(value = "lastName", required = false) final String lastName,
            @RequestParam(value = "mobile", required = false) final String mobile,
            @RequestParam(value = "passwordHash", required = false) final String passwordHash) {
        
        try {
            final Medic medic = medicService.createOrUpdateMedic(
                email, licenseNumber, specialty, idNumber, firstName, lastName, mobile, passwordHash);
            
            return new ModelAndView("redirect:/medics/" + medic.getId());
            
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("medic-form");
            mav.addObject("error", "Error creating medic: " + e.getMessage());
            mav.addObject("email", email);
            mav.addObject("licenseNumber", licenseNumber);
            mav.addObject("specialty", specialty);
            mav.addObject("idNumber", idNumber);
            mav.addObject("firstName", firstName);
            mav.addObject("lastName", lastName);
            mav.addObject("mobile", mobile);
            return mav;
        }
    }
    
    @GetMapping("/new")
    public ModelAndView newMedicForm() {
        final ModelAndView mav = new ModelAndView("medic-form");
        return mav;
    }
}
