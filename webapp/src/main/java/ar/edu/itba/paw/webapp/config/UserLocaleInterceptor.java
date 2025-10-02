package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

@Component
public class UserLocaleInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserLocaleInterceptor.class);

    @Autowired
    private PatientService patientService;

    @Autowired
    private MedicService medicService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                PawUserDetails userDetails = (PawUserDetails) auth.getPrincipal();

                User user = null;
                if (userDetails.isPatient()) {
                    user = patientService.findById(userDetails.getRoleId()).getUser();
                } else if (userDetails.isMedic()) {
                    user = medicService.findById(userDetails.getRoleId()).getUser();
                } else {
                    throw new InvalidStateException();
                }

                if (user != null && user.getLocale() != null) {
                    Locale userLocale = Locale.forLanguageTag(user.getLocale());
                    LocaleResolver localeResolver = new SessionLocaleResolver();
                    localeResolver.setLocale(request, response, userLocale);

                    LOGGER.debug("Set user locale to {} for user {}", user.getLocale(), user.getId());
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Error setting user locale: {}", e.getMessage());
        }

        return true;
    }
}
