package com.example.softwarecompany.api;

import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.exception.BusinessException;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.example.softwarecompany.api")
public class ApiExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> business(BusinessException e) {
        HttpStatus status = switch (e) {
            case EntityNotFoundException ignored -> HttpStatus.NOT_FOUND;
            case DuplicateEntityException ignored -> HttpStatus.CONFLICT;
            case ValidationException ignored -> HttpStatus.BAD_REQUEST;
            case InvalidOperationException ignored -> HttpStatus.UNPROCESSABLE_CONTENT;
            case AuthenticationException ignored -> HttpStatus.UNAUTHORIZED;
            default -> HttpStatus.BAD_REQUEST;
        };
        return build(status, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> invalidBody(MethodArgumentNotValidException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", fields);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> badArgument(Exception e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message, Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        if (fields != null) {
            body.put("fields", fields);
        }
        return ResponseEntity.status(status).body(body);
    }
}
