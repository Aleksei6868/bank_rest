package ru.gorshkov.bank_rest.exception.customExceptions;

public class DuplicateCardException extends RuntimeException{
    public DuplicateCardException(String message) {
        super(message);
    }
}
