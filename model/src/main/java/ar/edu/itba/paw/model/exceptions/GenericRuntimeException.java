package ar.edu.itba.paw.model.exceptions;

public abstract class GenericRuntimeException extends RuntimeException{
    private final int statusCode;
    private final String message;

    public GenericRuntimeException(int statusCode, String message) {
        super();
        this.statusCode = statusCode;
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
