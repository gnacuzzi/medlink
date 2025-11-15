package ar.edu.itba.paw.persistence.utils;

import java.util.Locale;

public class SqlLikeUtils {

    // Escapea los caracteres especiales de SQL LIKE (%, _, \) y agrega wildcards
    // Usar siempre con ESCAPE '\' en las queries
    public static String escapeLikePattern(final String raw) {
        if (raw == null) {
            return null;
        }
        
        final String s = raw.trim().toLowerCase(Locale.ROOT);
        
        // Importante: escapar \ primero, después % y _
        final String escaped = s
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        
        return "%" + escaped + "%";
    }

    private SqlLikeUtils() {
        throw new UnsupportedOperationException("Utility class");
    }
}
