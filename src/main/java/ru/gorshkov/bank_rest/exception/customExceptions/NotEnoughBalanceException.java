package ru.gorshkov.bank_rest.exception.customExceptions;

public class NotEnoughBalanceException extends RuntimeException {
    public NotEnoughBalanceException(String message) { super(message); }
}
