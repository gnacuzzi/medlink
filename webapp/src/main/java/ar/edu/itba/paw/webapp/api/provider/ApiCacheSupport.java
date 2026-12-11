package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.CacheControl;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Cache condicional (ETag + 304) para los GET de detalle y contenido de archivos.
 * El cliente revalida siempre ({@code max-age=0, must-revalidate}) y el server
 * responde 304 si el ETag sigue vigente.
 */
public final class ApiCacheSupport {

    private ApiCacheSupport() {
    }

    public static CacheControl revalidate() {
        final CacheControl cacheControl = new CacheControl();
        cacheControl.setPrivate(true);
        cacheControl.setMaxAge(0);
        cacheControl.setMustRevalidate(true);
        return cacheControl;
    }

    public static EntityTag eTagOf(final UUID id, final LocalDateTime updatedAt) {
        final String seed = id + "|" + updatedAt;
        return new EntityTag(sha256Hex(seed.getBytes(StandardCharsets.UTF_8)));
    }

    public static EntityTag eTagOf(final UUID id, final LocalDateTime updatedAt, final String representation) {
        final String seed = id + "|" + updatedAt + "|" + representation;
        return new EntityTag(sha256Hex(seed.getBytes(StandardCharsets.UTF_8)));
    }

    public static EntityTag eTagOf(final byte[] content) {
        return new EntityTag(sha256Hex(content == null ? new byte[0] : content));
    }

    public static EntityTag eTagOfRepresentation(final Object... fields) {
        final String representation = Arrays.stream(fields)
                .map(value -> Objects.toString(value, null))
                // Length prefixes distinguish adjacent values even when text contains delimiters.
                .map(value -> value == null ? "-1:" : value.length() + ":" + value)
                .collect(Collectors.joining());
        return eTagOf(representation.getBytes(StandardCharsets.UTF_8));
    }

    public static <T> Predicate<T> requireIfMatch(final String ifMatch, final Function<T, EntityTag> currentTag) {
        if (ifMatch == null || ifMatch.isBlank()) {
            throw new WebApplicationException(428);
        }
        if ("*".equals(ifMatch.trim())) {
            throw new InvalidParameterException("If-Match requires the ETag from a detail response");
        }
        final String[] tags = ifMatch.split(",");
        return version -> {
            final String current = currentTag.apply(version).toString();
            return Arrays.stream(tags).map(String::trim).anyMatch(current::equals);
        };
    }

    /**
     * Devuelve un builder 304 listo si las precondiciones del request matchean, o null si hay que
     * responder el recurso completo.
     */
    public static Response.ResponseBuilder preconditions(final Request request, final EntityTag eTag) {
        final Response.ResponseBuilder builder = request.evaluatePreconditions(eTag);
        if (builder == null) {
            return null;
        }
        return builder.tag(eTag).cacheControl(revalidate());
    }

    private static String sha256Hex(final byte[] bytes) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] hash = digest.digest(bytes);
            final StringBuilder hex = new StringBuilder(hash.length * 2);
            for (final byte b : hash) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
