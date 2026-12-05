package ar.edu.itba.paw.persistence.utils;

import java.sql.SQLException;

public final class SqlErrors {

    private SqlErrors() {
    }

    public static boolean hasState(final Throwable failure, final String state) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && state.equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
