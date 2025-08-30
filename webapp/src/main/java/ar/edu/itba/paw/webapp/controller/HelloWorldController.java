package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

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

    @GetMapping({ "", "/" })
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
