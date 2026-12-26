package com.olugbayike.taskManager;

import com.olugbayike.taskManager.exceptions.TaskNotFoundException;
import com.olugbayike.taskManager.exceptions.EmailFoundException;
import com.olugbayike.taskManager.exceptions.UsernameFoundException;
import com.olugbayike.taskManager.exceptions.RefreshTokenException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.LocalDateTime;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
//        Map<String, Object> errors = new LinkedHashMap<>();
//        errors.put("timestamp", LocalDateTime.now());
//        errors.put("status", HttpStatus.BAD_REQUEST.value());
//        errors.put("errors", );
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(err -> Map.of("field", err.getField(), "message", err.getDefaultMessage()))
                .toList();
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                errors
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> errors = ex.getConstraintViolations()
                .stream()
                .map(v -> Map.of("field", v.getPropertyPath().toString(), "message", v.getMessage()))
                .toList();

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                errors
        );
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleTaskNotFoundException(TaskNotFoundException ex) {
        String error = ex.getMessage();

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                error
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(EmailFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserEmailExists(EmailFoundException ex) {
        String error = ex.getMessage();

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                error
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(UsernameFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUsernameExists(UsernameFoundException ex) {
        String error = ex.getMessage();;

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                error
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        String error = ex.getMessage();

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                error
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(RefreshTokenException.class)
    public ResponseEntity<ApiErrorResponse> handleRefreshTokenException(RefreshTokenException ex) {
        String error = ex.getMessage();

        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                error
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex
    ) {
        ApiErrorResponse response = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ApiErrorResponse handleSecurityException(Exception exception) {
        ApiErrorResponse response = null;
        // TODO send this stack trace to an observability tool
        exception.printStackTrace();

        if (exception instanceof BadCredentialsException) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "The username or password is incorrect");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.UNAUTHORIZED.value(),
                    error
            );

            return response;
        }

        if (exception instanceof AccountStatusException) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "The account is locked");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.FORBIDDEN.value(),
                    error
            );
        }

        if (exception instanceof AccessDeniedException) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "You are not authorized to access this resource");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.FORBIDDEN.value(),
                    error
            );
        }

        if (exception instanceof SignatureException) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "The JWT signature is invalid");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.FORBIDDEN.value(),
                    error
            );
        }

        if (exception instanceof ExpiredJwtException) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "The JWT token has expired");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.FORBIDDEN.value(),
                    error
            );
        }

        if (response == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", exception.getMessage());
            error.put("description", "Unknown internal server error.");

            response = new ApiErrorResponse(
                    LocalDateTime.now(),
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    error
            );
        }

        return response;
    }
}
