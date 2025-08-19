package ro.***REMOVED***.alinmiron.domain.exceptions;

/**
 * Domain exception for when a student cannot be found.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String message) {
        super(message);
    }

    public StudentNotFoundException(Integer id) {
        super("Student with ID " + id + " not found");
    }

    public StudentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

}
