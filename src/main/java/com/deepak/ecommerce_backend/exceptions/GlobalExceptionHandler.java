package com.deepak.ecommerce_backend.exceptions;

import com.deepak.ecommerce_backend.dto.APIErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<APIErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return buildAPIErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<APIErrorResponse> handleDuplicateEmailException(DuplicateEmailException ex) {
        return buildAPIErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(NoItemsInCartException.class)
    public ResponseEntity<APIErrorResponse> handleNoItemsInCartException(NoItemsInCartException ex) {
        return buildAPIErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<APIErrorResponse> handleInsufficientStockException(InsufficientStockException ex) {
        return buildAPIErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(OrderNotCancellableException.class)
    public ResponseEntity<APIErrorResponse> handleOrderNotCancellableException(OrderNotCancellableException ex) {
        return buildAPIErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }


    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<APIErrorResponse> handleDuplicateCategoryException(DuplicateCategoryException ex) {
        return buildAPIErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<APIErrorResponse> handleGeneralException(RuntimeException ex){
        log.error("Unhandled Exception", ex);
        return buildAPIErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<APIErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex){
        return buildAPIErrorResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<APIErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex){
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return buildAPIErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), errors);
    }


    private ResponseEntity<APIErrorResponse> buildAPIErrorResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new APIErrorResponse(
                httpStatus.name(),
                message,
                httpStatus.value(),
                Instant.now()
        ));
    }
    private ResponseEntity<APIErrorResponse> buildAPIErrorResponse(HttpStatus httpStatus, String message, Map<String, String> errors) {
        return ResponseEntity.status(httpStatus).body(new APIErrorResponse(
                httpStatus.name(),
                message,
                httpStatus.value(),
                Instant.now()
        ));
    }
}
