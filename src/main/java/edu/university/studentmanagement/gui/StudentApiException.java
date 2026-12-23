package edu.university.studentmanagement.gui;

/**
 * An error returned by the student API, or a failure to reach it.
 * A status of {@code 0} means the API could not be contacted.
 */
public class StudentApiException extends RuntimeException {

    private final int statusCode;

    public StudentApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public StudentApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public boolean isConnectionError() {
        return statusCode == 0;
    }
}
