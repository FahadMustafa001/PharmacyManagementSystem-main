package exceptions;

public class StockUnavailableException extends Exception {

    public StockUnavailableException(String message) {
        super(message);
    }

    public StockUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
