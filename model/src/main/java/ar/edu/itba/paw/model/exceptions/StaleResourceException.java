package ar.edu.itba.paw.model.exceptions;

public class StaleResourceException extends GenericRuntimeException {

    public StaleResourceException() {
        super(412, "The resource changed. Reload it before trying again.");
    }
}
