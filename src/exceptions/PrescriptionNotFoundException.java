package exceptions;

public class PrescriptionNotFoundException extends Exception {

    public PrescriptionNotFoundException(String message) {
        super(message);
    }

    public PrescriptionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
