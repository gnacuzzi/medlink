package ar.edu.itba.paw.model.exceptions;

public class FileNotFoundException extends GenericRuntimeException {
    
    public FileNotFoundException() {
        super(StatusCodes.NOT_FOUND, "File not found");
    }
    
    public FileNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
