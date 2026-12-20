package com.github.jinlee3511.simplebank.exceptions;

import com.github.jinlee3511.simplebank.customer.CustomerNotFoundException;
import com.github.jinlee3511.simplebank.customer.DuplicateEmailException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmailException(DuplicateEmailException e) {
        log.warn("Duplicate Email", e);
        return ResponseEntity.status(ErrorCode.DUPLICATE_EMAIL.getHttpStatus()) /// 409
                .body(ErrorResponse.of(ErrorCode.DUPLICATE_EMAIL, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // @Valid viodation error
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Invalid request: {}", errorMessage);
        return ResponseEntity.status(ErrorCode.INVALID_REQUEST.getHttpStatus()) /// 400
                .body(ErrorResponse.of(ErrorCode.INVALID_REQUEST, errorMessage));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class) // Jackson fails to convert JSON to Java Object
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("Malformed Request Body: {}", e.getMessage()); // not server error, so only print message
        return ResponseEntity.status(ErrorCode.INVALID_REQUEST.getHttpStatus())
                .body(ErrorResponse.of(ErrorCode.INVALID_REQUEST, "Malformed request body"));
                                                        // Preventing sending default JSON conversion error to client
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFoundException(CustomerNotFoundException e) {
        log.warn("Customer Not Found: {}", e.getMessage());
        return ResponseEntity.status(ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus()) /// 404
                .body(ErrorResponse.of(ErrorCode.CUSTOMER_NOT_FOUND, e.getMessage()));
    }
}
