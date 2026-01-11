package com.campus.eventmanagement.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom Exception Class
 * Used for custom business logic exceptions
 */
public class CustomException extends RuntimeException {

    private final HttpStatus status;

    /**
     * Constructor with message
     * @param message Error message
     */
    public CustomException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }

    /**
     * Constructor with message and status
     * @param message Error message
     * @param status HTTP status code
     */
    public CustomException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    /**
     * Get HTTP status
     * @return HttpStatus
     */
    public HttpStatus getStatus() {
        return status;
    }
}
