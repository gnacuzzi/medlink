package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.UserRole;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Controller
@RequestMapping("/")
public class HelloWorldController {

    private final UserService us;

    @Autowired
    public HelloWorldController(final UserService us) {
        this.us = us;
    }

    @GetMapping({"", "/"})
    public ModelAndView index() {
        final ModelAndView mav = new ModelAndView("index");
        mav.addObject("name", "World");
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
        final User u = us.create(
                "1234567890",
                "John",
                "Doe",
                email,
                "1234567890",
                "1234567890",
                UserRole.PATIENT);
        return new ModelAndView("redirect:/users?id=" + u.getId());
    }

    // @RequestMapping("/")
    // public ModelAndView helloWorld() {
    // final ModelAndView mav = new ModelAndView("index");
    // mav.addObject("user", us.findById(1).get());
    // return mav;
    // }
}
