package com.olugbayike.taskManager.exceptions;

public class EmailFoundException extends RuntimeException {
    public EmailFoundException() {
        super("Email already exists.");
    }

    public EmailFoundException(String message) {
        super(message);
    }

    public EmailFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
