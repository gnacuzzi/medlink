package ar.edu.itba.paw.webapp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private LocaleResolver localeResolver;

    private static final List<Locale> SUPPORTED_LOCALES = Arrays.asList(
            Locale.forLanguageTag("es"),
            Locale.forLanguageTag("en"));

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            Locale browserLocale = getBestMatchingLocale(request);
            if (browserLocale != null) {
                localeResolver.setLocale(request, response, browserLocale);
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
