package ru.cheseve.subs.subscription.exception;

public class EmptyCustomerIdsException extends RuntimeException {

    public EmptyCustomerIdsException(String message) {
        super(message);
    }

    public EmptyCustomerIdsException(String message, Throwable cause) {
        super(message, cause);
    }

    public EmptyCustomerIdsException(Throwable cause) {
        super(cause);
    }
}
