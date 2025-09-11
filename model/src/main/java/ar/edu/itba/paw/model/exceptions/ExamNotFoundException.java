package ar.edu.itba.paw.model.exceptions;

public class ExamNotFoundException extends GenericRuntimeException {
    
    public ExamNotFoundException() {
        super(StatusCodes.NOT_FOUND, "Exam not found");
    }
    
    public ExamNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
