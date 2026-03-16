package com.dakinnir.authservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<Class<? extends Exception>, HttpStatus> EXCEPTION_STATUS_MAP = Map.of(
            EmailAlreadyExistsException.class, HttpStatus.CONFLICT,
            InvalidEmailPasswordException.class, HttpStatus.BAD_REQUEST,
            InvalidTokenException.class, HttpStatus.BAD_REQUEST
    );

    private ResponseEntity<ErrorResponse> buildResponse(
            String message,
            HttpStatus status,
            String path
    ) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                message,
                status.value(),
                path
        );

        return new ResponseEntity<>(error, status);
    }

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return buildResponse(errors, HttpStatus.BAD_REQUEST, request.getRequestURI());
    }

    // 404 errors
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NoHandlerFoundException ex,
            HttpServletRequest request
    ) {

        return buildResponse("Resource not found", HttpStatus.NOT_FOUND, request.getRequestURI());
    }

    // Catch all other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(
            Exception ex,
            HttpServletRequest request
    ) {

        log.error("Unhandled exception", ex);

        HttpStatus status = EXCEPTION_STATUS_MAP.entrySet().stream()
                .filter(e -> e.getKey().isAssignableFrom(ex.getClass()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);

        return buildResponse(ex.getMessage(), status, request.getRequestURI());
    }
}