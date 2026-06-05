package ru.cheseve.subs.exception;

public class CustomerNotFoundException extends NotFoundException {

    public CustomerNotFoundException(Long customerId)
    {
        super("Customer with id=%d not found".formatted(customerId));
    }

    public CustomerNotFoundException(String message) {
        super(message);
    }

    public CustomerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public CustomerNotFoundException(Throwable cause) {
        super(cause);
    }
}
