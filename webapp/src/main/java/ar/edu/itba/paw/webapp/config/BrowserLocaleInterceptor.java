package ar.edu.itba.paw.webapp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Component
public class BrowserLocaleInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(BrowserLocaleInterceptor.class);

    private static final List<Locale> SUPPORTED_LOCALES = Arrays.asList(
            Locale.forLanguageTag("es"),
            Locale.forLanguageTag("en"));

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            // Solo aplicar para usuarios no autenticados
            if (request.getUserPrincipal() == null) {
                // Verificar si ya hay un locale en la sesión
                LocaleResolver localeResolver = (LocaleResolver) request
                        .getAttribute("org.springframework.web.servlet.LocaleResolver");
                if (localeResolver != null) {
                    Locale currentLocale = localeResolver.resolveLocale(request);

                    // Si no hay locale en sesión, usar el del navegador
                    if (currentLocale == null || currentLocale.equals(Locale.forLanguageTag("en"))) {
                        Locale browserLocale = getBestMatchingLocale(request);
                        if (browserLocale != null) {
                            localeResolver.setLocale(request, response, browserLocale);
                            LOGGER.debug("Set browser locale to {} for anonymous user", browserLocale);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Error setting browser locale: {}", e.getMessage());
        }

        return true;
    }

    private Locale getBestMatchingLocale(HttpServletRequest request) {
        String acceptLanguage = request.getHeader("Accept-Language");
        if (acceptLanguage != null && !acceptLanguage.isEmpty()) {
            List<Locale.LanguageRange> languageRanges = Locale.LanguageRange.parse(acceptLanguage);
            Locale bestMatch = Locale.lookup(languageRanges, SUPPORTED_LOCALES);
            return bestMatch;
        }
        return null;
    }
}
