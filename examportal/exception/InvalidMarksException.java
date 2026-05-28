package exception;

/**
 * InvalidMarksException - Custom Exception
 * OOP Concept: Exception Handling
 */
public class InvalidMarksException extends Exception {

    public InvalidMarksException(String message) {
        super(message);
    }

    public InvalidMarksException(String message, Throwable cause) {
        super(message, cause);
    }
}
