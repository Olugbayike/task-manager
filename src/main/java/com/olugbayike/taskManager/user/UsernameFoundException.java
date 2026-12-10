package com.olugbayike.taskManager.user;

public class UsernameFoundException extends RuntimeException{

    public UsernameFoundException() {
        super("Username already exists.");
    }

    public UsernameFoundException(String message) {
        super(message);
    }

    public UsernameFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
