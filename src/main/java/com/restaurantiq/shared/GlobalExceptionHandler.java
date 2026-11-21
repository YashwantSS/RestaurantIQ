package com.restaurantiq.shared;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> handle(ApiException ex, HttpServletRequest request) { return response(ex.status(), ex.getMessage(), request); }
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class, org.springframework.http.converter.HttpMessageNotReadableException.class})
    ResponseEntity<?> invalid(Exception ex, HttpServletRequest request) {
        String message = ex instanceof MethodArgumentNotValidException m && m.getBindingResult().getFieldError() != null
                ? m.getBindingResult().getFieldError().getField() + " " + m.getBindingResult().getFieldError().getDefaultMessage() : "Request validation failed";
        return response(HttpStatus.BAD_REQUEST, message, request);
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    ResponseEntity<?> conflict(Exception ex, HttpServletRequest request) { return response(HttpStatus.CONFLICT, "Request conflicts with existing data", request); }
    private ResponseEntity<?> response(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now(), "status", status.value(), "error", status.getReasonPhrase(), "message", message, "path", request.getRequestURI()));
    }
}
