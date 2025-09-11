package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
}