package ar.edu.itba.paw.model.exceptions;

public class PageNotFoundException extends GenericRuntimeException {
    public PageNotFoundException() {
        super(StatusCodes.NOT_FOUND, "exception.pageNotFound");
    }
}
