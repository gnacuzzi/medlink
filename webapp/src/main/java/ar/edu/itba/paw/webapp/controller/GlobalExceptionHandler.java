package ar.edu.itba.paw.webapp.controller;

import javax.servlet.http.HttpServletRequest;

import ar.edu.itba.paw.model.exceptions.*;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({UserNotFoundException.class, MedicNotFoundException.class, 
                      PatientNotFoundException.class, ExamNotFoundException.class, 
                      FileNotFoundException.class, PageNotFoundException.class})
    public ModelAndView handleEntityNotFound(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({DuplicateEntityException.class, InvalidParameterException.class})
    public ModelAndView handleBadRequest(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }
}
