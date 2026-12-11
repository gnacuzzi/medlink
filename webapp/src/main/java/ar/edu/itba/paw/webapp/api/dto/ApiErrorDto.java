package ar.edu.itba.paw.webapp.api.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RFC 7807 problem details body ({@code application/problem+json}).
 * {@code errors} es un extension member con los errores por campo.
 */
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiErrorDto {

    public static final String DEFAULT_TYPE = "about:blank";

    private String type = DEFAULT_TYPE;
    private String title;
    private int status;
    private String detail;
    private String instance;
    private List<ApiFieldErrorDto> errors;

    public ApiErrorDto() {
        // Required by JAXB/Jersey serializers.
    }

    public static ApiErrorDto of(final int status, final String title, final String detail) {
        final ApiErrorDto dto = new ApiErrorDto();
        dto.status = status;
        dto.title = title;
        dto.detail = detail;
        return dto;
    }

    public static ApiErrorDto of(final int status,
                                 final String title,
                                 final String detail,
                                 final Map<String, String> fieldErrors) {
        final ApiErrorDto dto = of(status, title, detail);
        if (fieldErrors != null) {
            dto.errors = fieldErrors.entrySet().stream()
                    .map(entry -> ApiFieldErrorDto.of(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());
        }
        return dto;
    }

    public static ApiErrorDto withErrors(final int status,
                                         final String title,
                                         final String detail,
                                         final List<ApiFieldErrorDto> fieldErrors) {
        final ApiErrorDto dto = of(status, title, detail);
        dto.errors = fieldErrors;
        return dto;
    }

    public ApiErrorDto withInstance(final String instance) {
        this.instance = instance;
        return this;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public int getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    public String getInstance() {
        return instance;
    }

    public List<ApiFieldErrorDto> getErrors() {
        return errors;
    }
}
