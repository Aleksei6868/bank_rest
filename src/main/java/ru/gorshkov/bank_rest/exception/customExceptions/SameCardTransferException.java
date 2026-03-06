package ru.gorshkov.bank_rest.exception.customExceptions;

public class SameCardTransferException extends RuntimeException{
    public SameCardTransferException(String message) {
        super(message);
    }
}
