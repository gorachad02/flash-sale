package com.ecommerce.sale.common.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException exception, HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "Requested resource not found",
                exception.getLocalizedMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(InvalidConstraintException.class)
    public ResponseEntity<ErrorResponse> handleInvalidConstraint(InvalidConstraintException exception, HttpServletRequest request){
        var errorResponse = ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "Invalid input constraint",
                exception.getLocalizedMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse>  handleValidationExceptions(MethodArgumentNotValidException exception, HttpServletRequest request){
        Map<String,String> errors = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(
                error -> errors.put(error.getField(), error.getDefaultMessage())
        );

        var errorResponse = ErrorResponse.validationProblem(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                exception.getLocalizedMessage(),
                request.getRequestURI(),
                errors
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainExceptions(DomainException exception, HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.CONFLICT,
                "Invalid domain state",
                exception.getLocalizedMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalExceptions(Exception exception, HttpServletRequest request){
        var errorResponse = ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.",
                exception.getLocalizedMessage(),
                request.getRequestURI()
        );
        log.error("An unexpected error occurred :", exception);
        return ResponseEntity.internalServerError().body(errorResponse);
    }

}

