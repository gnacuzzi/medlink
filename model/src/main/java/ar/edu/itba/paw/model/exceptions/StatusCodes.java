package ar.edu.itba.paw.model.exceptions;

public class StatusCodes {
    private StatusCodes(){}
    public static final int NOT_FOUND = 404;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int CONFLICT = 409;
    public static final int INTERNAL_SERVER_ERROR = 500;
}
