package ar.edu.itba.paw.webapp.config;

import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

public class StaticCacheFilter extends OncePerRequestFilter {

    private static final String IMMUTABLE = "public, max-age=31536000, immutable";
    private static final Pattern HASHED_NEXT_ASSET = Pattern.compile(
            "/_next/static/(?:chunks|media)/(?:[\\w.-]+/)*(?:[\\w.-]+[.-])?[a-f0-9]{16,64}(?:-s(?:\\.p)?)?"
                    + "\\.(?:js|css|woff2?|png|jpe?g|svg|webp|avif|ico|gif)");

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response,
                                    final FilterChain chain) throws ServletException, IOException {
        final String path = request.getServletPath();
        if (isPublicStaticResource(request, path)) {
            response.setHeader("Cache-Control", HASHED_NEXT_ASSET.matcher(path).matches() ? IMMUTABLE : "no-cache");
        }
        chain.doFilter(request, response);
    }

    private boolean isPublicStaticResource(final HttpServletRequest request, final String path) throws IOException {
        if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())) {
            return false;
        }
        if (path == null || "/api".equals(path) || path.startsWith("/api/")
                || path.startsWith("/WEB-INF") || path.startsWith("/META-INF")) {
            return false;
        }
        final String staticPath = path.isEmpty() ? "/" : path;
        final String resource = staticPath.endsWith("/") ? staticPath + "index.html" : staticPath;
        return request.getServletContext().getResource(resource) != null;
    }
}
