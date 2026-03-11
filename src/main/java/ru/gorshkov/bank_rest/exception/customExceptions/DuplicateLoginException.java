package ru.gorshkov.bank_rest.exception.customExceptions;

public class DuplicateLoginException extends RuntimeException {
    public DuplicateLoginException(String message) {
        super(message);
    }
}
