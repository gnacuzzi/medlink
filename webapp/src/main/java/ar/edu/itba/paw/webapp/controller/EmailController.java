package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/email-test")
public class EmailTestController {

    @Autowired
    private final EmailService emailService;

    @Autowired
    public EmailTestController(final EmailService emailService) {
        this.emailService = emailService;
    }

    //emailService.sendExamRequestEmail(emailDestino, exam);

   
}
