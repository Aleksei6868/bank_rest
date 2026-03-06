package ru.gorshkov.bank_rest.exception.customExceptions;

public class CardNotActiveException extends RuntimeException{
    public CardNotActiveException(String message) {
        super(message);
    }
}
