package com.example.codemetrics.exception;

public class DuplicateEventException extends RuntimeException {
    public DuplicateEventException(String eventId) {
        super("Event with ID '" + eventId + "' already exists. Duplicate submission ignored.");
    }
}
