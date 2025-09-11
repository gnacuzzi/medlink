package ar.edu.itba.paw.webapp.controller;

import javax.servlet.http.HttpServletRequest;

import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
/*
    @ExceptionHandler(Exception.class)
    public ModelAndView handleAny(Exception ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

 */

    @ExceptionHandler(PageNotFoundException.class)
    public ModelAndView handle404(HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", "The requested resource was not found.");
        return mav;
    }


}
