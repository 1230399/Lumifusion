package utils;

/**
 * Exception thrown when a user is not authorized to perform an action
 */
public class UnauthorizedException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a new instance with the specified message
     *
     * @param message the exception message
     */
    public UnauthorizedException(String message) {
        super(message);
    }

    /**
     * Creates a new instance with the specified message and cause
     *
     * @param message the exception message
     * @param cause   the exception cause
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}