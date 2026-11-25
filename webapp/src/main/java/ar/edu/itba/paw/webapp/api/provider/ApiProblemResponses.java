package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.dto.ApiFieldErrorDto;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Single construction point for API problem details, including errors emitted by
 * Spring Security before a request reaches Jersey.
 */
public final class ApiProblemResponses {

    public static final String PROBLEM_JSON = "application/problem+json";

    private ApiProblemResponses() {
    }

    public static Response response(final int status, final String detail, final UriInfo uriInfo) {
        final ApiErrorDto body = body(status, detail, requestInstance(uriInfo));
        final Response.ResponseBuilder builder = Response.status(status)
                .type(PROBLEM_JSON)
                .header("Cache-Control", "no-store")
                .entity(body);
        if (status == Response.Status.UNAUTHORIZED.getStatusCode()) {
            builder.header("WWW-Authenticate", "Bearer");
        }
        return builder.build();
    }

    public static ApiErrorDto body(final int status, final String detail, final String instance) {
        return ApiErrorDto.of(status, title(status), safeDetail(status, detail))
                .withInstance(instance);
    }

    public static String title(final int status) {
        if (status == 428) {
            return "Precondition Required";
        }
        final Response.StatusType statusInfo = Response.Status.fromStatusCode(status);
        return statusInfo == null ? "HTTP Error" : statusInfo.getReasonPhrase();
    }

    public static String safeDetail(final int status, final String detail) {
        if (status >= 500) {
            return "An unexpected error occurred.";
        }
        if (detail != null && !detail.trim().isEmpty()) {
            return detail;
        }
        switch (status) {
            case 400:
                return "The request is invalid.";
            case 401:
                return "Authentication is required to access this resource.";
            case 403:
                return "You do not have permission to access this resource.";
            case 404:
                return "The requested resource was not found.";
            case 405:
                return "The HTTP method is not supported for this resource.";
            case 406:
                return "The requested response media type is not supported.";
            case 409:
                return "The request conflicts with the current resource state.";
            case 415:
                return "The request media type is not supported.";
            case 422:
                return "Validation failed.";
            case 428:
                return "Send the detail ETag in If-Match before updating the resource.";
            default:
                return "The request could not be completed.";
        }
    }

    public static void writeServletProblem(final HttpServletRequest request,
                                           final HttpServletResponse response,
                                           final int status) throws IOException {
        final ApiErrorDto body = body(status, null, request == null ? null : request.getRequestURI());
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(PROBLEM_JSON);
        response.setHeader("Cache-Control", "no-store");
        if (status == HttpServletResponse.SC_UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "Bearer");
        }
        response.getWriter().write(toJson(body));
    }

    static String toJson(final ApiErrorDto body) {
        final StringBuilder json = new StringBuilder(192);
        json.append('{')
                .append("\"type\":").append(quoted(body.getType())).append(',')
                .append("\"title\":").append(quoted(body.getTitle())).append(',')
                .append("\"status\":").append(body.getStatus()).append(',')
                .append("\"detail\":").append(quoted(body.getDetail())).append(',')
                .append("\"instance\":").append(quoted(body.getInstance()));
        if (body.getErrors() != null) {
            json.append(",\"errors\":[");
            for (int i = 0; i < body.getErrors().size(); i++) {
                if (i > 0) {
                    json.append(',');
                }
                final ApiFieldErrorDto error = body.getErrors().get(i);
                json.append('{')
                        .append("\"field\":").append(quoted(error.getField())).append(',')
                        .append("\"message\":").append(quoted(error.getMessage()))
                        .append('}');
            }
            json.append(']');
        }
        return json.append('}').toString();
    }

    private static String quoted(final String value) {
        if (value == null) {
            return "null";
        }
        final StringBuilder escaped = new StringBuilder(value.length() + 2).append('"');
        for (int i = 0; i < value.length(); i++) {
            final char character = value.charAt(i);
            switch (character) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.append('"').toString();
    }

    private static String requestInstance(final UriInfo uriInfo) {
        try {
            return uriInfo == null ? null : uriInfo.getRequestUri().getPath();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
