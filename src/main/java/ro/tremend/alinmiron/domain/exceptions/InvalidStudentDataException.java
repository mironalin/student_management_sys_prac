package ro.***REMOVED***.alinmiron.domain.exceptions;

/**
 * Domain exception for invalid student data or business rule violations.
 */
public class InvalidStudentDataException extends RuntimeException {

    public InvalidStudentDataException(String message) {
        super(message);
    }

    public InvalidStudentDataException(String message, Throwable cause) {
        super(message, cause);
    }

}
