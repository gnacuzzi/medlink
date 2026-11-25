package ar.edu.itba.paw.webapp.config;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.header.writers.CacheControlHeadersWriter;

import javax.servlet.ServletContext;
import java.net.URI;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(Parameterized.class)
public class StaticCacheFilterTest {

    private static final String CONTEXT = "/paw2025b-09";
    private static final String IMMUTABLE = "public, max-age=31536000, immutable";
    private static final String SECURITY_DEFAULT = "no-cache, no-store, max-age=0, must-revalidate";

    @Parameterized.Parameters(name = "{0} {1}")
    public static Object[][] paths() {
        return new Object[][]{
                {"GET", "/_next/static/chunks/3d472bf21eb05b7d.css", true, IMMUTABLE},
                {"HEAD", "/_next/static/chunks/app/page-6c26748c46d97e32.js", true, IMMUTABLE},
                {"GET", "/_next/static/media/1234567890abcdef-s.p.woff2", true, IMMUTABLE},
                {"GET", "/_next/static/chunks/main.js", true, "no-cache"},
                {"GET", "/logo.png", true, "no-cache"},
                {"GET", "/_next/static/media/logo.8f539fdc.png", true, "no-cache"},
                {"GET", "/", true, "no-cache"},
                {"GET", "/appointments/detail/", true, "no-cache"},
                {"GET", "/404.html", true, "no-cache"},
                {"GET", "/_next/static/chunks/0123456789abcdef.js", false, SECURITY_DEFAULT},
                {"GET", "/api/files/0123456789abcdef/content", true, "private, max-age=0, must-revalidate"},
                {"POST", "/_next/static/chunks/0123456789abcdef.js", true, SECURITY_DEFAULT},
        };
    }

    private final String method;
    private final String path;
    private final boolean exists;
    private final String expected;

    public StaticCacheFilterTest(String method, String path, boolean exists, String expected) {
        this.method = method;
        this.path = path;
        this.exists = exists;
        this.expected = expected;
    }

    @Test
    public void appliesTheCachePolicyUnderTheWarContextPath() throws Exception {
        final ServletContext servletContext = mock(ServletContext.class);
        if (exists) {
            final String resource = path.endsWith("/") ? path + "index.html" : path;
            when(servletContext.getResource(resource)).thenReturn(URI.create("file:" + resource).toURL());
        }
        final MockHttpServletRequest request = new MockHttpServletRequest(servletContext, method, CONTEXT + path);
        request.setContextPath(CONTEXT);
        request.setServletPath(path);
        final MockHttpServletResponse response = new MockHttpServletResponse();

        new StaticCacheFilter().doFilter(request, response, (req, res) -> {
            if (path.startsWith("/api/")) {
                response.addHeader("Cache-Control", "private, max-age=0, must-revalidate");
            }
            new CacheControlHeadersWriter().writeHeaders(request, response);
        });

        assertEquals(List.of(expected), response.getHeaders("Cache-Control"));
    }
}
