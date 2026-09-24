package ar.edu.itba.paw.webapp.api.provider;

import javax.ws.rs.core.CacheControl;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.UUID;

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
