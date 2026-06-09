package ar.edu.itba.paw.webapp.api.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.Map;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiErrorDto {

    private int status;
    private String title;
    private String detail;
    private Map<String, String> fieldErrors;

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
        return dto;
    }
}
