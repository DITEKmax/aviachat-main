package ru.rutmiit.aviachat.model.exception;

public class BrainUnavailableException extends RuntimeException {

    public BrainUnavailableException(String message) {
        super(message);
    }

    public BrainUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
