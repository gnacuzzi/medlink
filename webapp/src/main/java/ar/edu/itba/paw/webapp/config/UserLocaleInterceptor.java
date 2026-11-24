package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;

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

    @Autowired
    private LocaleResolver localeResolver;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            LOGGER.debug("UserLocaleInterceptor: auth = {}, isAuthenticated = {}",
                    auth != null ? auth.getName() : "null",
                    auth != null ? auth.isAuthenticated() : "false");

            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                PawUserDetails userDetails = (PawUserDetails) auth.getPrincipal();
                LOGGER.debug("UserLocaleInterceptor: roleId = {}, isPatient = {}, isMedic = {}",
                        userDetails.getRoleId(), userDetails.isPatient(), userDetails.isMedic());

                User user = null;
                if (userDetails.isPatient()) {
                    user = patientService.findById(userDetails.getRoleId())
                            .map(ar.edu.itba.paw.model.Patient::getUser)
                            .orElse(null);
                } else if (userDetails.isMedic()) {
                    user = medicService.findById(userDetails.getRoleId())
                            .map(ar.edu.itba.paw.model.Medic::getUser)
                            .orElse(null);
                } else {
                    throw new InvalidStateException();
                }

                LOGGER.debug("UserLocaleInterceptor: user = {}, locale = {}",
                        user != null ? user.getId() : "null",
                        user != null ? user.getLocale() : "null");

                if (user != null && user.getLocale() != null) {
                    Locale userLocale = Locale.forLanguageTag(user.getLocale());
                    localeResolver.setLocale(request, response, userLocale);
                    LocaleContextHolder.setLocale(userLocale);

                    LOGGER.info("UserLocaleInterceptor: Set user locale to {} for user {}", user.getLocale(),
                            user.getId());
                } else {
                    LOGGER.debug("UserLocaleInterceptor: No locale to set for user {}",
                            user != null ? user.getId() : "null");
                }
            } else {
                LOGGER.debug("UserLocaleInterceptor: User not authenticated, skipping");
            }
        } catch (Exception e) {
            LOGGER.warn("Error setting user locale: {}", e.getMessage(), e);
        }

        return true;
    }
}
