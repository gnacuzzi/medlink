package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Shared parsing policy for path, query and command parameters.
 */
public final class ApiParameters {

    private ApiParameters() {
    }

    public static UUID optionalUuid(final String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static UUID requiredUuid(final String value, final String message) {
        final UUID id = optionalUuid(value);
        if (id == null) {
            throw new InvalidParameterException(message);
        }
        return id;
    }

    public static List<UUID> uuidList(final List<String> values, final String message) {
        if (values == null) {
            return Collections.emptyList();
        }
        return values.stream()
                .map(value -> requiredUuid(value, message))
                .collect(Collectors.toList());
    }

    public static LocalDate optionalDate(final String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDateTime optionalDateTime(final String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime requiredTime(final String value, final String message) {
        if (isBlank(value)) {
            throw new InvalidParameterException(message);
        }
        try {
            return LocalTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidParameterException(message);
        }
    }

    public static <E extends Enum<E>> E optionalEnum(final String value, final Class<E> enumType) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static <E extends Enum<E>> E requiredEnum(final String value,
                                                      final Class<E> enumType,
                                                      final String message) {
        final E parsed = optionalEnum(value, enumType);
        if (parsed == null) {
            throw new InvalidParameterException(message);
        }
        return parsed;
    }

    private static boolean isBlank(final String value) {
        return value == null || value.trim().isEmpty();
    }
}
