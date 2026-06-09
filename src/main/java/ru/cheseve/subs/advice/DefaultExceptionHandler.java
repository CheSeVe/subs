package ru.cheseve.subs.advice;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.cheseve.subs.integration.crm.exception.CrmClientException;
import ru.cheseve.subs.dto.ExceptionResponse;
import ru.cheseve.subs.subscription.exception.EmptyCustomerIdsException;
import ru.cheseve.subs.exception.NotFoundException;
import ru.cheseve.subs.subscription.exception.SubscriptionAlreadyExistsException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class DefaultExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleNotFound(NotFoundException ex) {
        log.warn("Not found: {}", ex.getMessage());
        ExceptionResponse exceptionResponse = new ExceptionResponse(ex.getMessage());
        return new ResponseEntity<>(exceptionResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(SubscriptionAlreadyExistsException.class)
    public ResponseEntity<ExceptionResponse> handleSubscriptionAlreadyExists(SubscriptionAlreadyExistsException ex) {
        log.warn("Subscription already exists: {}", ex.getMessage());
        ExceptionResponse exceptionResponse = new ExceptionResponse(ex.getMessage());
        return new ResponseEntity<>(exceptionResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmptyCustomerIdsException.class)
    public ResponseEntity<ExceptionResponse> handleEmptyCustomerIds(EmptyCustomerIdsException ex) {
        log.warn("No nonnull ids in request: {}", ex.getMessage());
        ExceptionResponse exceptionResponse = new ExceptionResponse(ex.getMessage());
        return new ResponseEntity<>(exceptionResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleArgumentNotValid(MethodArgumentNotValidException ex) {
        List<ExceptionResponse.FieldValidationError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError ->
                        new ExceptionResponse.FieldValidationError(
                                fieldError.getField(),
                                fieldError.getDefaultMessage()))
                .toList();

        log.info("Validation errors: {}", errors);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ExceptionResponse("Validation failed", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ExceptionResponse> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        ExceptionResponse exceptionResponse = new ExceptionResponse(ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exceptionResponse);
    }

    @ExceptionHandler(CrmClientException.class)
    public ResponseEntity<ExceptionResponse> handleCrmClient(CrmClientException ex) {
        log.warn("CRM integration failed: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ExceptionResponse("CRM service is unavailable"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("invalid request body, cause: {}", ex.getMostSpecificCause().getMessage());
        return findCause(ex, InvalidFormatException.class)
                .filter(cause -> cause.getTargetType() != null)
                .filter(cause -> cause.getTargetType().isEnum())
                .map(this::handleInvalidEnumValue)
                .orElseGet(() -> ResponseEntity
                        .badRequest()
                        .body(new ExceptionResponse("Invalid request body")));
    }

    private <T extends Throwable> Optional<T> findCause(Throwable throwable, Class<T> targetType) {
        while (throwable != null) {
            if (targetType.isInstance(throwable)) {
                return Optional.of(targetType.cast(throwable));
            }

            throwable = throwable.getCause();
        }
        return Optional.empty();
    }

    private ResponseEntity<ExceptionResponse> handleInvalidEnumValue(
            InvalidFormatException ex
    ) {
        String fieldName = extractFieldName(ex);
        Object rejectedValue = ex.getValue();
        Class<?> enumType = ex.getTargetType();

        String allowedValues = Arrays.stream(enumType.getEnumConstants())
                .map(value -> ((Enum<?>) value).name())
                .collect(Collectors.joining(", "));

        String errorMessage = String.format(
                "Invalid value '%s'. Allowed values: %s", rejectedValue, allowedValues);

        return ResponseEntity.badRequest()
                .body(new ExceptionResponse(
                        "Invalid request body",
                        List.of(new ExceptionResponse.FieldValidationError(fieldName, errorMessage))
                ));
    }

    private String extractFieldName(InvalidFormatException ex) {
        String fieldName = null;

        for (JacksonException.Reference reference : ex.getPath()) {
            if (reference.getPropertyName() != null) {
                fieldName = reference.getPropertyName();
            }
        }
        return fieldName != null ? fieldName : "unknown";
    }
}
