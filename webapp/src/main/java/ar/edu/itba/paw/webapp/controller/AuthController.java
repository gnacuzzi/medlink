package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.form.RequestNewPasswordForm;
import ar.edu.itba.paw.webapp.form.SetNewPasswordForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;
import java.util.UUID;

@Controller
@RequestMapping("/")
public class AuthController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final PasswordResetService passwordResetService;

    @Autowired
    public AuthController(final PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @RequestMapping(value = "/request-new-password", method = RequestMethod.GET)
    public ModelAndView requestNewPasswordForm(@ModelAttribute("requestNewPasswordForm") final RequestNewPasswordForm form) {
        return new ModelAndView("request-new-password");
    }

    @RequestMapping(value = "/request-new-password", method = RequestMethod.POST)
    public ModelAndView requestNewPassword(@Valid @ModelAttribute("requestNewPasswordForm") final RequestNewPasswordForm form,
                                          final BindingResult bindingResult) {
        LOGGER.info("POST /request-new-password called for email: {}", form.getEmail());
        
        if (bindingResult.hasErrors()) {
            LOGGER.warn("Form validation errors for password reset request: {}", bindingResult.getAllErrors());
            return requestNewPasswordForm(form);
        }

        try {
            passwordResetService.requestReset(form.getEmail());
            LOGGER.info("Password reset service call completed for email: {}", form.getEmail());
        } catch (Exception e) {
            LOGGER.error("Error processing password reset request for email: {}", form.getEmail(), e);
            // We don't show the error to prevent email enumeration
        }

        // Always show success message to prevent email enumeration
        LOGGER.info("Returning success response for password reset request: {}", form.getEmail());
        ModelAndView mav = new ModelAndView("request-new-password");
        mav.addObject("success", true);
        return mav;
    }

    @RequestMapping(value = "/reset-password", method = RequestMethod.GET)
    public ModelAndView resetPasswordForm(@RequestParam("token") String token,
                                         @ModelAttribute("setNewPasswordForm") final SetNewPasswordForm form) {
        LOGGER.info("GET /reset-password called with token: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");

        // Validate token exists and is not expired
        UUID userId = passwordResetService.validateToken(token);
        if (userId == null) {
            LOGGER.warn("Invalid or expired token provided: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");
            ModelAndView mav = new ModelAndView("reset-password");
            mav.addObject("tokenError", true);
            return mav;
        }

        LOGGER.info("Valid token confirmed for user: {}", userId);
        form.setToken(token);
        return new ModelAndView("reset-password");
    }

    @RequestMapping(value = "/reset-password", method = RequestMethod.POST)
    public ModelAndView resetPassword(@Valid @ModelAttribute("setNewPasswordForm") final SetNewPasswordForm form,
                                     final BindingResult bindingResult) {

        LOGGER.info("POST /reset-password called with token from form: [{}] (len={})",
                    form.getToken(), form.getToken() != null ? form.getToken().length() : -1);
        
        if (bindingResult.hasErrors()) {
            LOGGER.warn("Form validation errors for password reset: {}", bindingResult.getAllErrors());
            return new ModelAndView("reset-password");
        }

        try {
            passwordResetService.confirmReset(form.getToken(), form.getPassword());
            
            LOGGER.info("Password successfully reset via controller for token: {}...", 
                       form.getToken() != null && form.getToken().length() > 8 ? form.getToken().substring(0, 8) : "null");
            ModelAndView mav = new ModelAndView("reset-password");
            mav.addObject("success", true);
            return mav;
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Failed to reset password in controller - invalid or expired token: {}", e.getMessage());
            ModelAndView mav = new ModelAndView("reset-password");
            mav.addObject("tokenError", true);
            return mav;
        } catch (Exception e) {
            LOGGER.error("Unexpected error resetting password in controller", e);
            ModelAndView mav = new ModelAndView("reset-password");
            mav.addObject("error", true);
            return mav;
        }
    }
}
