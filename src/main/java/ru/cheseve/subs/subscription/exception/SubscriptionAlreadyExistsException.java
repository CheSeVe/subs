package ru.cheseve.subs.subscription.exception;

public class SubscriptionAlreadyExistsException extends RuntimeException {

    public SubscriptionAlreadyExistsException(String message) {
        super(message);
    }

    public SubscriptionAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public SubscriptionAlreadyExistsException(Throwable cause) {
        super(cause);
    }
}
