package com.github.jinlee3511.simplebank.exceptions;

import com.github.jinlee3511.simplebank.customer.CustomerNotFoundException;
import com.github.jinlee3511.simplebank.customer.DuplicateEmailException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Invalid request: {}", errorMessage);
        return ResponseEntity.status(ErrorCode.INVALID_REQUEST.getHttpStatus()) /// 400
                .body(ErrorResponse.of(ErrorCode.INVALID_REQUEST, errorMessage));
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFoundException(CustomerNotFoundException e) {
        log.warn("Customer Not Found: {}", e.getMessage());
        return ResponseEntity.status(ErrorCode.CUSTOMER_NOT_FOUND.getHttpStatus()) /// 404
                .body(ErrorResponse.of(ErrorCode.CUSTOMER_NOT_FOUND, e.getMessage()));
    }
}
