package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/")
public class HelloWorldController {

    private UserService us;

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

    @GetMapping("/user/{userId}")
    public ModelAndView userById(@PathVariable("userId") final long userId) {
        final ModelAndView mav = new ModelAndView("user");
        final User user = us.findById(userId)
                .orElseGet(() -> new User(userId, "Desconocido"));
        mav.addObject("user", user);
        return mav;
    }

//    @RequestMapping("/")
//    public ModelAndView helloWorld() {
//        final ModelAndView mav = new ModelAndView("index");
//        mav.addObject("user", us.findById(1).get());
//        return mav;
//    }
}
