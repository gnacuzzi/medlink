package ar.edu.itba.paw.webapp.controller;

import javax.servlet.http.HttpServletRequest;

import ar.edu.itba.paw.model.exceptions.*;
import org.springframework.beans.TypeMismatchException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ UserNotFoundException.class, MedicNotFoundException.class,
            PatientNotFoundException.class, ExamNotFoundException.class,
            FileNotFoundException.class, PageNotFoundException.class,
            AppointmentNotFoundException.class })
    public ModelAndView handleEntityNotFound(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({ DuplicateEntityException.class, InvalidParameterException.class, 
            InvalidTokenException.class, DataInconsistencyException.class,
            IOException.class})
    public ModelAndView handleBadRequest(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({ TypeMismatchException.class, MethodArgumentTypeMismatchException.class })
    public ModelAndView handleTypeMismatch(HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", "Invalid parameter format in the URL.");
        return mav;
    }

    @RequestMapping("/403")
    public ModelAndView forbidden() {
        return new ModelAndView("error/403");
    }

}
