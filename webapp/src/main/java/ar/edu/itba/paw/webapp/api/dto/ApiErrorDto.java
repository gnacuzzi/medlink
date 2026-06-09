package ar.edu.itba.paw.webapp.api.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiErrorDto {

    private int status;
    private String title;
    private String detail;
    private Map<String, String> fieldErrors;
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
        dto.fieldErrors = fieldErrors;
        if (fieldErrors != null) {
            dto.errors = fieldErrors.entrySet().stream()
                    .map(entry -> ApiFieldErrorDto.of(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());
        }
        return dto;
    }

    public int getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public List<ApiFieldErrorDto> getErrors() {
        return errors;
    }
}
