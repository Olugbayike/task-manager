package com.olugbayike.taskManager.user;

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
