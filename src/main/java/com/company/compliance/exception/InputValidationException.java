package com.company.compliance.exception;

/** Indicates that customer-supplied input does not satisfy the expected format. */
public class InputValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InputValidationException(String message) {
        super(message);
    }

    public InputValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
