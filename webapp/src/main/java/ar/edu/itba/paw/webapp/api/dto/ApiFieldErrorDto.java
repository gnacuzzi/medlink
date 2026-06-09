package ar.edu.itba.paw.webapp.api.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiFieldErrorDto {

    private String field;
    private String message;

    public ApiFieldErrorDto() {
        // Required by JAXB/Jersey serializers.
    }

    public static ApiFieldErrorDto of(final String field, final String message) {
        final ApiFieldErrorDto dto = new ApiFieldErrorDto();
        dto.field = field;
        dto.message = message;
        return dto;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }
}
