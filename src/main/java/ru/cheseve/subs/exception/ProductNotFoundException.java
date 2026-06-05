package ru.cheseve.subs.exception;

public class ProductNotFoundException extends NotFoundException {

    public ProductNotFoundException(Long productId) {
        super("Product with id=%d not found".formatted(productId));
    }

    public ProductNotFoundException(String message) {
        super(message);
    }

    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProductNotFoundException(Throwable cause) {
        super(cause);
    }
}
