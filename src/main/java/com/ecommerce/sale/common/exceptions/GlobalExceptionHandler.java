package com.ecommerce.sale.common.exceptions;

import com.ecommerce.sale.cart.exceptions.CartExpiredException;
import com.ecommerce.sale.cart.exceptions.CartLimitExceedException;
import com.ecommerce.sale.payment.exceptions.DuplicateIdempotencyKeyException;
import com.ecommerce.sale.payment.exceptions.PaymentException;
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
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException( ResourceNotFoundException exception ,HttpServletRequest request){

        log.warn("Resource not found {}", exception.getMessage());

        var errorResponse = ErrorResponse.of(
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND",
                "Requested resource was not found",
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

    @ExceptionHandler(CartLimitExceedException.class)
    public ResponseEntity<ErrorResponse> handleCartLimitExceedException(HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.CONFLICT,
                "CART_LIMIT_EXCEEDED",
                "Cart limit exceeds from the set limit.",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(CartExpiredException.class)
    public ResponseEntity<ErrorResponse> handleCartExpiredException(HttpServletRequest request){
        var errorResponse = ErrorResponse.of(
                HttpStatus.CONFLICT,
                "CART_EXPIRED",
                "Cart expired",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(DuplicateIdempotencyKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateIdempotencyKeyException(HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.CONFLICT,
                "IDEMPOTENCY_KEY_CONFLICT",
                "This idempotency key has already been used for a different request.",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorResponse> handlePaymentException(PaymentException exception,HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.BAD_GATEWAY,
                "PAYMENT_ERROR",
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainExceptions( DomainException exception, HttpServletRequest request){

        var errorResponse = ErrorResponse.of(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                exception.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalExceptions( Exception exception, HttpServletRequest request){

        log.error("Unhandled exception at {}", request.getRequestURI(), exception);

        var errorResponse = ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred.",
                request.getRequestURI()
        );
        return ResponseEntity.internalServerError().body(errorResponse);
    }

}

